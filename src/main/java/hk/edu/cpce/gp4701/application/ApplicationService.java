package hk.edu.cpce.gp4701.application;

import hk.edu.cpce.gp4701.model.Account;
import hk.edu.cpce.gp4701.model.AdmissionApplication;
import hk.edu.cpce.gp4701.model.ProgrammeLevel;
import hk.edu.cpce.gp4701.school.ProgrammeLevelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class ApplicationService {

    private final AdmissionApplicationRepository applicationRepository;
    private final ProgrammeLevelRepository programmeLevels;

    public ApplicationService(AdmissionApplicationRepository applicationRepository,
                              ProgrammeLevelRepository programmeLevels) {
        this.applicationRepository = applicationRepository;
        this.programmeLevels = programmeLevels;
    }

    @Transactional
    public AdmissionApplication submitApplication(Account member, Long programmeId, Integer level) {
        // 1. Locate the correct ProgrammeLevel using dual type-safe numeric comparisons
        ProgrammeLevel progLevel = programmeLevels.findAll().stream()
                .filter(pl -> pl.getProgramme() != null && 
                              pl.getProgramme().getId() != null &&
                              pl.getLevel() != null &&
                              // Type-Safe comparison for BIGINT (Long)
                              pl.getProgramme().getId().longValue() == programmeId.longValue() && 
                              // Type-Safe comparison for TINYINT (Byte/Short/Integer)
                              pl.getLevel().intValue() == level.intValue())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No admission seats are offered for this specific program and level."));

        // 2. BR04 Check: Verify deadline using Hong Kong Time Zone
        LocalDateTime nowHK = LocalDateTime.now(ZoneId.of("Asia/Hong_Kong"));
        if (progLevel.getProgramme().getApplicationDeadline() != null &&
                nowHK.isAfter(progLevel.getProgramme().getApplicationDeadline())) {
            throw new IllegalStateException("Submission rejected: The application deadline for this program has passed.");
        }

        // 3. Duplicate Prevention: Check if the user already applied for this specific program and grade level
        boolean hasDuplicate = applicationRepository.findByMemberOrderBySubmittedAtDesc(member).stream()
                .anyMatch(app -> app.getProgrammeLevel().getId().equals(progLevel.getId()));
        
        if (hasDuplicate) {
            throw new IllegalStateException("Duplicate entry: You have already submitted an application for this program and level.");
        }

        // 4. Populate and save properties
        AdmissionApplication application = new AdmissionApplication();
        application.setMember(member);
        application.setProgrammeLevel(progLevel);
        application.setSubmittedAt(nowHK);
        application.setDecision(null);        // Initial state: Pending
        application.setPublishedAt(null);      // Initially unpublished
        application.setOfferResponse(null);    // No response yet
        application.setRespondedAt(null);

        return applicationRepository.save(application);
    }

    @Transactional
    public void recordOfferResponse(Long id, Account member, String response) {
        AdmissionApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));

        if (!app.getMember().getId().equals(member.getId())) {
            throw new SecurityException("Access denied.");
        }
        if (app.getPublishedAt() == null || !"Success".equalsIgnoreCase(app.getDecision())) {
            throw new IllegalStateException("No active published offer is available to respond to.");
        }
        if (app.getOfferResponse() != null) {
            throw new IllegalStateException("Response locked: You have already submitted a response for this offer.");
        }

        // BR08: Save user response with Hong Kong timestamp
        app.setOfferResponse(response);
        app.setRespondedAt(LocalDateTime.now(ZoneId.of("Asia/Hong_Kong")));
        
        applicationRepository.save(app);
    }
}
