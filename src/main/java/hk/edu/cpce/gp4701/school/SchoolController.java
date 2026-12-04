package hk.edu.cpce.gp4701.school;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import hk.edu.cpce.gp4701.application.AdmissionApplicationRepository;
import hk.edu.cpce.gp4701.model.Programme;
import hk.edu.cpce.gp4701.model.ProgrammeLevel;

@Controller
public class SchoolController {
    private static final String CHIP_HKDSE_CORE =
            "bg-blue-100 text-blue-800 text-xs font-bold px-2 py-0.5 rounded";
    private static final String CHIP_HKDSE_ELECTIVE =
            "bg-slate-200 text-slate-700 text-xs font-bold px-2 py-0.5 rounded";
    private static final String CHIP_IB_GROUP =
            "bg-amber-100 text-amber-800 text-xs font-bold px-2 py-0.5 rounded";
    private static final String CHIP_IB_CORE =
            "bg-emerald-100 text-emerald-800 text-xs font-bold px-2 py-0.5 rounded";

    private static final Map<String, List<CourseItem>> OUTLINES_BY_PROGRAMME_NAME;
    private static final Map<String, String> SUBTITLES_BY_PROGRAMME_NAME;

    static {
        Map<String, List<CourseItem>> outlines = new LinkedHashMap<>();
        outlines.put("HKDSE Programme", List.of(
                new CourseItem(
                        "Core",
                        "English Language & Literature (DSE-ENG)",
                        "Develops advanced academic reading, argumentative writing, listening, and public speaking skills. Includes School-Based Assessment (SBA) modules on literary texts and contemporary media.",
                        CHIP_HKDSE_CORE),
                new CourseItem(
                        "Core",
                        "Chinese Language & Cultural Studies (DSE-CHI)",
                        "Covers classical Chinese prose, modern literature analysis, practical writing, and oral communication, strengthening bilingual fluency and cultural literacy.",
                        CHIP_HKDSE_CORE),
                new CourseItem(
                        "Core + Extended",
                        "Mathematics & Calculus / Statistics M1 & M2 (DSE-MAT)",
                        "Compulsory part spans algebra, geometry, trigonometry, and probability. Senior students may take Extended Part Module 1 (Calculus & Statistics) or Module 2 (Algebra & Calculus).",
                        CHIP_HKDSE_CORE),
                new CourseItem(
                        "Electives",
                        "STEM Sciences, ICT & Humanities Electives",
                        "Students select 2–3 electives from Physics, Chemistry, Biology, Information & Communication Technology (ICT), Economics, Business Accounting & Financial Studies (BAFS), and World History.",
                        CHIP_HKDSE_ELECTIVE)
        ));
        outlines.put("IB Programme", List.of(
                new CourseItem(
                        "Group 1 & 2",
                        "Studies in Language & Literature / Language Acquisition",
                        "Offered at Higher Level (HL) and Standard Level (SL) in English A: Literature, Chinese A: Language & Literature, and French/Spanish B, fostering critical literary appreciation.",
                        CHIP_IB_GROUP),
                new CourseItem(
                        "Group 3 & 4",
                        "Individuals & Societies / Experimental Sciences",
                        "Includes Economics, Global Politics, Psychology, Physics, Chemistry, Biology, and Computer Science. Incorporates laboratory Internal Assessments (IA) and collaborative science projects.",
                        CHIP_IB_GROUP),
                new CourseItem(
                        "Group 5 & 6",
                        "Mathematics (AA / AI) & Visual Arts / Music",
                        "Offers Mathematics: Analysis and Approaches (AA) for theoretical/STEM tracks and Applications and Interpretation (AI) for data-driven modeling, alongside Visual Arts and Music.",
                        CHIP_IB_GROUP),
                new CourseItem(
                        "IB Core",
                        "Theory of Knowledge (TOK), Extended Essay (EE) & CAS",
                        "Mandatory core components cultivating epistemology inquiry (TOK), a 4,000-word independent academic research paper (EE), and experiential community service (CAS).",
                        CHIP_IB_CORE)
        ));
        OUTLINES_BY_PROGRAMME_NAME = Collections.unmodifiableMap(outlines);

        Map<String, String> subtitles = new LinkedHashMap<>();
        subtitles.put("HKDSE Programme", "Core & Elective Subject Descriptions (S1–S6)");
        subtitles.put("IB Programme", "IB Subject Groups & Diploma Core (S1–S6)");
        SUBTITLES_BY_PROGRAMME_NAME = Collections.unmodifiableMap(subtitles);
    }

    private final ProgrammeLevelRepository programmeLevels;
    private final AdmissionApplicationRepository applications;

    public SchoolController(ProgrammeLevelRepository programmeLevels,
                            AdmissionApplicationRepository applications) {
        this.programmeLevels = programmeLevels;
        this.applications = applications;
    }

    @GetMapping("/school/about")
    public String about() {
        return "school/about";
    }

    @GetMapping("/school/facilities")
    public String facilities() {
        return "school/facilities";
    }

    @GetMapping("/school/programmes")
    public String programmes() {
        return "school/programmes";
    }

    @GetMapping("/school/courses")
    public String courses(Model model) {
        List<ProgrammeLevel> allLevels = programmeLevels.findAll();
        allLevels.sort(Comparator.comparing((ProgrammeLevel pl) -> pl.getProgramme().getId())
                                 .thenComparing(ProgrammeLevel::getLevel));

        // Distinct programmes in the same id order used on the admission page.
        Map<Long, Programme> uniqueProgrammes = new LinkedHashMap<>();
        for (ProgrammeLevel pl : allLevels) {
            uniqueProgrammes.putIfAbsent(pl.getProgramme().getId(), pl.getProgramme());
        }

        model.addAttribute("programmes", new ArrayList<>(uniqueProgrammes.values()));
        model.addAttribute("outlinesByProgrammeName", OUTLINES_BY_PROGRAMME_NAME);
        model.addAttribute("subtitleByProgrammeName", SUBTITLES_BY_PROGRAMME_NAME);
        model.addAttribute("nowHkt", LocalDateTime.now(ZoneId.of("Asia/Hong_Kong")));
        return "school/courses";
    }

    @GetMapping("/school/admission-requirements")
    public String admissionRequirements(Model model) {
        List<ProgrammeLevel> allLevels = programmeLevels.findAll();
        allLevels.sort(Comparator.comparing((ProgrammeLevel pl) -> pl.getProgramme().getId())
                                 .thenComparing(ProgrammeLevel::getLevel));

        // Group levels by programme: Map<Programme, List<ProgrammeLevel>>
        Map<Programme, List<ProgrammeLevel>> programmeMap = new LinkedHashMap<>();
        Map<Long, Long> remainingByLevelId = new LinkedHashMap<>();
        for (ProgrammeLevel pl : allLevels) {
            programmeMap.computeIfAbsent(pl.getProgramme(), k -> new ArrayList<>()).add(pl);
            // Occupied seats use the same rule as the admin monitor:
            // active Success offers, excluding Declined offers that released a seat.
            long occupied = applications.countOccupiedSeats(pl.getId());
            remainingByLevelId.put(pl.getId(), Math.max(0, pl.getSeatLimit() - occupied));
        }

        model.addAttribute("programmeMap", programmeMap);
        model.addAttribute("remainingByLevelId", remainingByLevelId);
        model.addAttribute("nowHkt", LocalDateTime.now(ZoneId.of("Asia/Hong_Kong")));
        return "school/admission-requirements";
    }

    /**
     * One subject outline shown under a programme on the public Courses page.
     * Chip CSS is stored on the item so IB Core stays emerald and electives stay slate.
     */
    public static class CourseItem {
        private final String category;
        private final String title;
        private final String description;
        private final String chipCss;

        public CourseItem(String category, String title, String description, String chipCss) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.chipCss = chipCss;
        }

        public String getCategory() {
            return category;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getChipCss() {
            return chipCss;
        }
    }
}
