package hk.edu.cpce.gp4701.application;

import java.security.Principal;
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

import hk.edu.cpce.gp4701.identity.AccountRepository;
import hk.edu.cpce.gp4701.model.Account;
import hk.edu.cpce.gp4701.model.AdmissionApplication;
import hk.edu.cpce.gp4701.model.Programme;
import hk.edu.cpce.gp4701.model.ProgrammeLevel;
import hk.edu.cpce.gp4701.school.ProgrammeLevelRepository;

@Controller
@RequestMapping("/application")
public class ApplicationController {

    private final AccountRepository accountRepository;
    private final ProgrammeLevelRepository programmeLevels;
    private final AdmissionApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    public ApplicationController(AccountRepository accountRepository,
                                 ProgrammeLevelRepository programmeLevels,
                                 AdmissionApplicationRepository applicationRepository,
                                 ApplicationService applicationService) {
        this.accountRepository = accountRepository;
        this.programmeLevels = programmeLevels;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
    }

    private Account resolveCurrentMember(Principal principal) {
        if (principal != null && principal.getName() != null) {
            return accountRepository.findByEmail(principal.getName())
                    .orElseGet(() -> accountRepository.findByEmail("thl@cpce.edu.hk")
                            .orElseThrow(() -> new IllegalStateException("Member not found in database.")));
        }
        return accountRepository.findByEmail("thl@cpce.edu.hk")
                .orElseGet(() -> accountRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new IllegalStateException("No account found. Run SQL seed script first.")));
    }

    // U11: GET /application (List View)
    @GetMapping
    @Transactional(readOnly = true)
    public String myApplications(Principal principal, Model model) {
        Account member = resolveCurrentMember(principal);
        List<AdmissionApplication> applications = new ArrayList<>();
        try {
            applications = applicationRepository.findByMemberOrderBySubmittedAtDesc(member);
        } catch (Exception e) {
            System.err.println("Error fetching applications: " + e.getMessage());
        }

        model.addAttribute("account", member);
        model.addAttribute("applications", applications);
        return "application/list";
    }

    // U10: GET /application/new (Application Form)
    @GetMapping("/new")
    @Transactional(readOnly = true)
    public String newApplication(@RequestParam(required = false) Long programmeId,
                                 Principal principal,
                                 Model model) {
        Account account = resolveCurrentMember(principal);
        List<ProgrammeLevel> allLevels = programmeLevels.findAll();
        allLevels.sort(Comparator.comparing((ProgrammeLevel pl) -> pl.getProgramme().getId())
                                 .thenComparing(ProgrammeLevel::getLevel));

        Map<Programme, List<ProgrammeLevel>> programmeMap = new LinkedHashMap<>();
        for (ProgrammeLevel pl : allLevels) {
            programmeMap.computeIfAbsent(pl.getProgramme(), k -> new ArrayList<>()).add(pl);
        }

        model.addAttribute("account", account);
        model.addAttribute("programmeMap", programmeMap);
        model.addAttribute("selectedProgrammeId", programmeId);
        model.addAttribute("nowHkt", LocalDateTime.now(ZoneId.of("Asia/Hong_Kong")));
        return "application/new";
    }

    // U10: POST /application (Submit Form)
    @PostMapping
    public String handleApplyForm(@RequestParam("programmeId") Long programmeId,
                                  @RequestParam("level") Integer level,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        Account account = resolveCurrentMember(principal);
        try {
            applicationService.submitApplication(account, programmeId, level);
            return "redirect:/application?submitted=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/application/new";
        }
    }

    // U12: GET /application/{id} (Detail View)
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public String detail(@PathVariable Long id, Principal principal, Model model) {
        Account member = resolveCurrentMember(principal);
        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (!app.getMember().getId().equals(member.getId())) {
            throw new SecurityException("Access denied");
        }

        model.addAttribute("account", member);
        model.addAttribute("app", app);
        return "application/detail";
    }

    // U12: POST /application/{id}/accept
    @PostMapping("/{id}/accept")
    public String acceptOffer(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Account account = resolveCurrentMember(principal);
        try {
            applicationService.recordOfferResponse(id, account, "ACCEPTED");
            return "redirect:/application/" + id + "?responded=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/application/" + id;
        }
    }

    // U12: POST /application/{id}/decline
    @PostMapping("/{id}/decline")
    public String declineOffer(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Account account = resolveCurrentMember(principal);
        try {
            applicationService.recordOfferResponse(id, account, "DECLINED");
            return "redirect:/application/" + id + "?responded=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/application/" + id;
        }
    }
}
