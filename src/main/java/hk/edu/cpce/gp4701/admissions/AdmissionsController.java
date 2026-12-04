package hk.edu.cpce.gp4701.admissions;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hk.edu.cpce.gp4701.application.AdmissionApplicationRepository;
import hk.edu.cpce.gp4701.identity.AccountRepository;
import hk.edu.cpce.gp4701.model.AdmissionApplication;
import hk.edu.cpce.gp4701.model.Programme;
import hk.edu.cpce.gp4701.model.ProgrammeLevel;
import hk.edu.cpce.gp4701.notification.EmailNotificationService;
import hk.edu.cpce.gp4701.school.ProgrammeLevelRepository;

@Controller
@RequestMapping("/admin/admissions")
public class AdmissionsController {

    private static final ZoneId HKT = ZoneId.of("Asia/Hong_Kong");

    private final AdmissionApplicationRepository applicationRepository;
    private final ProgrammeLevelRepository programmeLevelRepository;
    private final AccountRepository accountRepository;
    private final EmailNotificationService emailNotificationService;

    public AdmissionsController(AdmissionApplicationRepository applicationRepository,
                                ProgrammeLevelRepository programmeLevelRepository,
                                AccountRepository accountRepository,
                                EmailNotificationService emailNotificationService) {
        this.applicationRepository = applicationRepository;
        this.programmeLevelRepository = programmeLevelRepository;
        this.accountRepository = accountRepository;
        this.emailNotificationService = emailNotificationService;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        AdmissionApplication app = applicationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        int seatLimit = app.getProgrammeLevel().getSeatLimit();
        long occupiedSeats = applicationRepository.countOccupiedSeats(app.getProgrammeLevel().getId());
        model.addAttribute("app", app);
        model.addAttribute("occupiedSeats", occupiedSeats);
        model.addAttribute("seatLimit", seatLimit);
        model.addAttribute("seatOccupancyRate",
                seatLimit > 0 ? (double) occupiedSeats / seatLimit * 100 : null);
        return "admissions/detail";
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long programmeId,
                       @RequestParam(required = false) Integer level,
                       @RequestParam(required = false) String decision,
                       @RequestParam(required = false) String publishState,
                       Model model) {
        List<ProgrammeLevel> allLevels = new ArrayList<>(programmeLevelRepository.findAll());
        allLevels.removeIf(pl -> pl == null || pl.getProgramme() == null || pl.getProgramme().getId() == null || pl.getLevel() == null);
        allLevels.sort(Comparator.comparing((ProgrammeLevel pl) -> pl.getProgramme().getId())
            .thenComparing(pl -> pl.getLevel()));

        List<AdmissionApplication> allApplications =
                applicationRepository.findAllWithDetailsOrderBySubmittedAtDesc();

        Map<Long, Long> waitlistedByLevelId = new LinkedHashMap<>();
        for (AdmissionApplication app : allApplications) {
            if ("WAIT".equalsIgnoreCase(app.getDecision()) && app.getProgrammeLevel() != null) {
                Long levelId = app.getProgrammeLevel().getId();
                if (levelId != null) {
                    Long waitlistedCount = waitlistedByLevelId.get(levelId);
                    waitlistedByLevelId.put(levelId, waitlistedCount == null ? 1L : waitlistedCount + 1L);
                }
            }
        }

        List<QuotaStat> quotaStats = new ArrayList<>();
        Map<Long, Programme> programmeMap = new LinkedHashMap<>();
        Map<Long, Long> remainingByLevelId = new LinkedHashMap<>();

        for (ProgrammeLevel pl : allLevels) {
            programmeMap.putIfAbsent(pl.getProgramme().getId(), pl.getProgramme());
            long occupied = applicationRepository.countOccupiedSeats(pl.getId());
            long waitlisted = waitlistedByLevelId.getOrDefault(pl.getId(), 0L);
            remainingByLevelId.put(pl.getId(), Math.max(0, pl.getSeatLimit() - occupied));
            quotaStats.add(new QuotaStat(
                    pl.getProgramme().getId(),
                    pl.getProgramme().getName(),
                    pl.getLevel().intValue(),
                    pl.getSeatLimit(),
                    occupied,
                    waitlisted
            ));
        }

        List<AdmissionApplication> applications = allApplications.stream()
                .filter(app -> programmeId == null || app.getProgrammeLevel().getProgramme().getId().equals(programmeId))
                .filter(app -> level == null || app.getProgrammeLevel().getLevel().intValue() == level)
                .filter(app -> matchesDecision(app, decision))
                .filter(app -> matchesPublishState(app, publishState))
                .toList();

        model.addAttribute("quotaStats", quotaStats);
        model.addAttribute("remainingByLevelId", remainingByLevelId);
        model.addAttribute("programmes", new ArrayList<>(programmeMap.values()));
        model.addAttribute("applications", applications);
        model.addAttribute("members", accountRepository.findByRoleOrderByIdDesc("MEMBER"));
        model.addAttribute("filterProgrammeId", programmeId);
        model.addAttribute("filterLevel", level);
        model.addAttribute("filterDecision", decision);
        model.addAttribute("filterPublishState", publishState);

        return "admissions/list";
    }

    // GET /admin/admissions/create-programme -> Show create-programme.html
    @GetMapping("/create-programme")
    public String showCreateForm(Model model) {
        Map<Long, Programme> programmeMap = new LinkedHashMap<>();
        for (ProgrammeLevel pl : programmeLevelRepository.findAll()) {
            if (pl != null && pl.getProgramme() != null && pl.getProgramme().getId() != null) {
                programmeMap.putIfAbsent(pl.getProgramme().getId(), pl.getProgramme());
            }
        }
        model.addAttribute("programmes", new ArrayList<>(programmeMap.values()));
        return "admissions/create-programme";
    }

    // POST /admin/admissions/create-programme -> Add or update ProgrammeLevel
    @PostMapping("/create-programme")
    public String createProgrammeLevel(@RequestParam("programmeId") Long programmeId,
                                       @RequestParam("level") Integer level,
                                       @RequestParam("seatLimit") Integer seatLimit,
                                       RedirectAttributes redirectAttributes) {
        try {
            List<ProgrammeLevel> existingLevels = programmeLevelRepository.findAll();

            for (ProgrammeLevel existing : existingLevels) {
                if (existing.getProgramme() != null &&
                    existing.getProgramme().getId() != null &&
                    existing.getProgramme().getId().longValue() == programmeId.longValue() &&
                    existing.getLevel() != null &&
                    existing.getLevel().intValue() == level.intValue()) {

                    existing.setSeatLimit(seatLimit);
                    programmeLevelRepository.save(existing);
                    redirectAttributes.addFlashAttribute("success",
                            "Updated " + existing.getProgramme().getName() + " S" + level + " seat limit to " + seatLimit + ".");
                    return "redirect:/admin/admissions";
                }
            }

            Programme parentProgramme = existingLevels.stream()
                    .filter(pl -> pl.getProgramme() != null &&
                                  pl.getProgramme().getId() != null &&
                                  pl.getProgramme().getId().longValue() == programmeId.longValue())
                    .map(pl -> pl.getProgramme())
                    .findFirst()
                    .orElse(null);

            if (parentProgramme == null) {
                redirectAttributes.addFlashAttribute("error", "Programme ID " + programmeId + " not found.");
                return "redirect:/admin/admissions";
            }

            ProgrammeLevel pl = new ProgrammeLevel();
            pl.setProgramme(parentProgramme);
            pl.setLevel(level.byteValue());
            pl.setSeatLimit(seatLimit);

            programmeLevelRepository.save(pl);
            redirectAttributes.addFlashAttribute("success",
                    "Added " + parentProgramme.getName() + " S" + level + " with " + seatLimit + " seats.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving programme level: " + e.getMessage());
        }
        return "redirect:/admin/admissions";
    }

    // POST /admin/admissions/delete-programme -> Delete ProgrammeLevel (Safe & Transactional)
    @PostMapping("/delete-programme")
    @Transactional
    public String deleteProgrammeLevel(@RequestParam("programmeId") Long programmeId,
                                       @RequestParam("level") Integer level,
                                       RedirectAttributes redirectAttributes) {
        try {
            ProgrammeLevel targetLevel = programmeLevelRepository.findAll().stream()
                    .filter(pl -> pl.getProgramme() != null &&
                                  pl.getProgramme().getId() != null &&
                                  pl.getProgramme().getId().longValue() == programmeId.longValue() &&
                                  pl.getLevel() != null &&
                                  pl.getLevel().intValue() == level.intValue())
                    .findFirst()
                    .orElse(null);

            if (targetLevel == null) {
                redirectAttributes.addFlashAttribute("error", "Programme level not found.");
                return "redirect:/admin/admissions";
            }

            long count = applicationRepository.findAllWithDetailsOrderBySubmittedAtDesc().stream()
                    .filter(app -> app.getProgrammeLevel() != null &&
                                   app.getProgrammeLevel().getId().longValue() == targetLevel.getId().longValue())
                    .count();

            if (count > 0) {
                redirectAttributes.addFlashAttribute("error",
                        "Cannot delete S" + level + ": There are " + count + " application(s) submitted for this level.");
                return "redirect:/admin/admissions";
            }

            programmeLevelRepository.deleteById(targetLevel.getId());
            programmeLevelRepository.flush(); // Forces database sync inside the safe block

            redirectAttributes.addFlashAttribute("success", "Programme Level S" + level + " deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting level: " + e.getMessage());
        }
        return "redirect:/admin/admissions";
    }

    private boolean matchesDecision(AdmissionApplication app, String decision) {
        if (decision == null || decision.isBlank()) {
            return true;
        }
        return app.getDecision() != null && app.getDecision().equalsIgnoreCase(decision);
    }

    private boolean matchesPublishState(AdmissionApplication app, String publishState) {
        if (publishState == null || publishState.isBlank()) {
            return true;
        }
        if ("PUBLISHED".equalsIgnoreCase(publishState)) {
            return app.getPublishedAt() != null;
        }
        if ("UNPUBLISHED".equalsIgnoreCase(publishState)) {
            return app.getPublishedAt() == null;
        }
        return true;
    }

    @PostMapping("/{id}/decision")
    @Transactional
    public String saveDecision(@PathVariable Long id,
                               @RequestParam(required = false) String decision,
                               RedirectAttributes redirectAttributes) {
        if (decision == null || decision.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please select a decision before saving.");
            return "redirect:/admin/admissions";
        }

        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        if (app.getPublishedAt() != null) {
            redirectAttributes.addFlashAttribute("error",
                    "Application #" + id + " is already published. Unpublish the result first to change the decision.");
            return "redirect:/admin/admissions";
        }

        String normalizedDecision;
        if ("Success".equalsIgnoreCase(decision)) {
            normalizedDecision = "SUCCESS";
        } else if ("Wait".equalsIgnoreCase(decision)) {
            normalizedDecision = "WAIT";
        } else if ("Fail".equalsIgnoreCase(decision)) {
            normalizedDecision = "FAIL";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid decision value.");
            return "redirect:/admin/admissions";
        }

        boolean alreadyOccupyingSeat = "SUCCESS".equalsIgnoreCase(app.getDecision())
                && (app.getOfferResponse() == null || !"DECLINED".equalsIgnoreCase(app.getOfferResponse()));

        if ("SUCCESS".equals(normalizedDecision) && !alreadyOccupyingSeat) {
            ProgrammeLevel pl = app.getProgrammeLevel();
            long occupied = applicationRepository.countOccupiedSeats(pl.getId());
            if (occupied >= pl.getSeatLimit()) {
                redirectAttributes.addFlashAttribute("error",
                        "Seat limit exceeded for " + pl.getProgramme().getName() + " S" + pl.getLevel()
                                + " (" + occupied + "/" + pl.getSeatLimit() + ") (BR07).");
                return "redirect:/admin/admissions";
            }
        }

        app.setDecision(normalizedDecision);
        applicationRepository.save(app);

        redirectAttributes.addFlashAttribute("success",
                "Decision for Application #" + id + " saved as " + normalizedDecision + ".");
        return "redirect:/admin/admissions";
    }

    // 合併功能：一鍵儲存審核決定、正式公布並發送通知信 (Safe from local Mail connection crashes!)
    @PostMapping("/{id}/save-and-publish")
    @Transactional
    public String saveAndPublish(@PathVariable Long id,
                                 @RequestParam(required = false) String decision,
                                 RedirectAttributes redirectAttributes) {
        if (decision == null || decision.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please select a decision before saving.");
            return "redirect:/admin/admissions";
        }

        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        String normalizedDecision;
        if ("Success".equalsIgnoreCase(decision)) {
            normalizedDecision = "SUCCESS";
        } else if ("Wait".equalsIgnoreCase(decision)) {
            normalizedDecision = "WAIT";
        } else if ("Fail".equalsIgnoreCase(decision)) {
            normalizedDecision = "FAIL";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid decision value.");
            return "redirect:/admin/admissions";
        }

        boolean alreadyOccupyingSeat = "SUCCESS".equalsIgnoreCase(app.getDecision())
                && (app.getOfferResponse() == null || !"DECLINED".equalsIgnoreCase(app.getOfferResponse()));

        if ("SUCCESS".equals(normalizedDecision) && !alreadyOccupyingSeat) {
            ProgrammeLevel pl = app.getProgrammeLevel();
            long occupied = applicationRepository.countOccupiedSeats(pl.getId());
            if (occupied >= pl.getSeatLimit()) {
                redirectAttributes.addFlashAttribute("error",
                        "Seat limit exceeded for " + pl.getProgramme().getName() + " S" + pl.getLevel()
                                + " (" + occupied + "/" + pl.getSeatLimit() + ") (BR07).");
                return "redirect:/admin/admissions";
            }
        }

        boolean isRepublish = (app.getPublishedAt() != null);
        app.setDecision(normalizedDecision);
        app.setPublishedAt(LocalDateTime.now(HKT));
        app.setOfferResponse(null);
        app.setRespondedAt(null);
        applicationRepository.save(app);

        String mailWarning = "";
        try {
            emailNotificationService.sendAdmissionResultPublishedEmail(app);
        } catch (Exception mailError) {
            // Logs mail exception to console, prevents crashing 500 error!
            System.err.println("Warning: Local SMTP mail server is not running: " + mailError.getMessage());
            mailWarning = " (Notification email skipped: local SMTP mail server is offline)";
        }

        String actionLabel = isRepublish ? "updated & re-published" : "saved & published";
        redirectAttributes.addFlashAttribute("success",
                "Application #" + id + " (" + normalizedDecision + ") " + actionLabel + " successfully." + mailWarning);
        return "redirect:/admin/admissions";
    }

    // BR09: Promote a waitlisted applicant to Success when a seat is available.
    @PostMapping("/{id}/promote")
    @Transactional
    public String promote(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        if (!"WAIT".equalsIgnoreCase(app.getDecision())) {
            redirectAttributes.addFlashAttribute("error",
                    "Only waitlisted (WAIT) applications can be promoted.");
            return "redirect:/admin/admissions";
        }

        if (app.getPublishedAt() == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Only published Wait results can be promoted (BR09). Publish Application #" + id + " first.");
            return "redirect:/admin/admissions";
        }

        ProgrammeLevel pl = app.getProgrammeLevel();
        long occupied = applicationRepository.countOccupiedSeats(pl.getId());
        if (occupied >= pl.getSeatLimit()) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot promote Application #" + id + ": no seats left for "
                            + pl.getProgramme().getName() + " S" + pl.getLevel()
                            + " (" + occupied + "/" + pl.getSeatLimit() + ") (BR07 / BR09).");
            return "redirect:/admin/admissions";
        }

        // BR09: saving the promotion publishes the updated Success result and notifies the applicant
        app.setDecision("SUCCESS");
        app.setPublishedAt(LocalDateTime.now(HKT));
        applicationRepository.save(app);

        try {
            emailNotificationService.sendAdmissionResultPublishedEmail(app);
        } catch (Exception mailError) {
            System.err.println("Warning: Email send failed: " + mailError.getMessage());
        }

        redirectAttributes.addFlashAttribute("success",
                "Application #" + id + " promoted from WAIT to SUCCESS, result published successfully.");
        return "redirect:/admin/admissions";
    }

    @PostMapping("/{id}/publish")
    @Transactional
    public String publishOne(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        if (app.getDecision() == null || app.getDecision().isBlank()) {
            redirectAttributes.addFlashAttribute("error",
                    "Please save a decision for Application #" + id + " before publishing.");
            return "redirect:/admin/admissions";
        }

        boolean isRepublish = (app.getPublishedAt() != null);
        if (!isRepublish) {
            app.setPublishedAt(LocalDateTime.now(HKT));
            applicationRepository.save(app);
        }

        try {
            emailNotificationService.sendAdmissionResultPublishedEmail(app);
        } catch (Exception mailError) {
            System.err.println("Warning: Email send failed: " + mailError.getMessage());
        }

        String message = isRepublish
                ? "Application #" + id + " updated (original publish time kept)."
                : "Application #" + id + " result (" + app.getDecision() + ") published successfully.";
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:/admin/admissions";
    }

    // Withdraw a published result so the decision can be edited and re-published.
    @PostMapping("/{id}/unpublish")
    @Transactional
    public String unpublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        if (app.getPublishedAt() == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Application #" + id + " is not published.");
            return "redirect:/admin/admissions";
        }

        boolean hadResponse = app.getOfferResponse() != null;
        app.setPublishedAt(null);
        app.setOfferResponse(null);
        app.setRespondedAt(null);
        applicationRepository.save(app);

        String message = "Application #" + id + " unpublished; the applicant can no longer see the result."
                + (hadResponse ? " Previous offer response has been reset." : "");
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:/admin/admissions";
    }

    @PostMapping("/publish-all")
    @Transactional
    public String publishAll(RedirectAttributes redirectAttributes) {
        List<AdmissionApplication> allApps = applicationRepository.findAllWithDetailsOrderBySubmittedAtDesc();
        LocalDateTime nowHkt = LocalDateTime.now(HKT);
        int publishedCount = 0;

        for (AdmissionApplication app : allApps) {
            if (app.getDecision() != null && !app.getDecision().isBlank() && app.getPublishedAt() == null) {
                app.setPublishedAt(nowHkt);
                applicationRepository.save(app);
                publishedCount++;

                try {
                    emailNotificationService.sendAdmissionResultPublishedEmail(app);
                } catch (Exception mailError) {
                    System.err.println("Warning: Email send failed: " + mailError.getMessage());
                }
            }
        }

        if (publishedCount == 0) {
            redirectAttributes.addFlashAttribute("error",
                    "No unpublished applications with saved decisions to publish.");
        } else {
            redirectAttributes.addFlashAttribute("success",
                    "Published " + publishedCount + " admission result(s) successfully.");
        }
        return "redirect:/admin/admissions";
    }
}