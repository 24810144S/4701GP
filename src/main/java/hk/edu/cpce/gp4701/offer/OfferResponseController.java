package hk.edu.cpce.gp4701.offer;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hk.edu.cpce.gp4701.application.AdmissionApplicationRepository;
import hk.edu.cpce.gp4701.model.Account;
import hk.edu.cpce.gp4701.model.AdmissionApplication;
import jakarta.servlet.http.HttpSession;

@Controller
public class OfferResponseController {

    private final AdmissionApplicationRepository applications;

    public OfferResponseController(AdmissionApplicationRepository applications) {
        this.applications = applications;
    }

    @PostMapping("/applications/{id}/offer")
    public String respondToOffer(@PathVariable Long id,
                                 @RequestParam("response") String response,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Account currentUser = (Account) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        Optional<AdmissionApplication> optApp = applications.findById(id);
        if (optApp.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Application record not found.");
            return "redirect:/applications";
        }

        AdmissionApplication app = optApp.get();

        if (!app.getMember().getId().equals(currentUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "You are not authorized to respond to this application.");
            return "redirect:/applications";
        }

        if (app.getPublishedAt() == null || !"Success".equalsIgnoreCase(app.getDecision())) {
            redirectAttributes.addFlashAttribute("error", "Offer response is only available for published successful applications (BR08).");
            return "redirect:/applications/" + id;
        }

        if (app.getOfferResponse() != null && !app.getOfferResponse().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "You have already submitted your offer response (" + app.getOfferResponse() + ").");
            return "redirect:/applications/" + id;
        }

        String normalizedResponse = response.trim().toUpperCase();
        if (!"ACCEPTED".equals(normalizedResponse) && !"DECLINED".equals(normalizedResponse)) {
            redirectAttributes.addFlashAttribute("error", "Invalid offer response option.");
            return "redirect:/applications/" + id;
        }

        app.setOfferResponse(normalizedResponse);
        app.setRespondedAt(LocalDateTime.now(ZoneId.of("Asia/Hong_Kong")));
        applications.save(app);

        if ("ACCEPTED".equals(normalizedResponse)) {
            redirectAttributes.addFlashAttribute("success", "Congratulations! You have officially ACCEPTED the admission offer.");
        } else {
            redirectAttributes.addFlashAttribute("success", "You have DECLINED the admission offer. Your reserved seat has been released (BR09).");
        }

        return "redirect:/applications/" + id;
    }
}