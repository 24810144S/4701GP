package hk.edu.cpce.gp4701.identity;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import hk.edu.cpce.gp4701.model.Account;
import hk.edu.cpce.gp4701.notification.EmailNotificationService;

@Controller
public class IdentityController {

    private static final ZoneId HKT = ZoneId.of("Asia/Hong_Kong");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailNotificationService emailNotificationService;

    public IdentityController(AccountRepository accountRepository,
                              PasswordEncoder passwordEncoder,
                              EmailNotificationService emailNotificationService) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailNotificationService = emailNotificationService;
    }

    @GetMapping("/register")
    public String register() {
        return "identity/register";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String fullName,
                                 @RequestParam String hkid,
                                 @RequestParam String phone,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 Model model) {
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        String trimmedName = fullName.strip();
        String trimmedHkid = hkid.strip().toUpperCase(Locale.ROOT);
        String trimmedPhone = phone.strip();

        if (trimmedName.isEmpty() || trimmedHkid.isEmpty() || trimmedPhone.isEmpty()
                || normalizedEmail.isEmpty() || password.length() < 6) {
            model.addAttribute("error", "Please fill in all required fields (password at least 6 characters).");
            model.addAttribute("fullName", trimmedName);
            model.addAttribute("hkid", trimmedHkid);
            model.addAttribute("phone", trimmedPhone);
            model.addAttribute("email", normalizedEmail);
            return "identity/register";
        }

        if (!trimmedPhone.matches("^[0-9]{8}$")) {
            model.addAttribute("error", "Telephone number must be exactly 8 digits.");
            model.addAttribute("fullName", trimmedName);
            model.addAttribute("hkid", trimmedHkid);
            model.addAttribute("phone", trimmedPhone);
            model.addAttribute("email", normalizedEmail);
            return "identity/register";
        }

        String rawHkid = trimmedHkid.replaceAll("[\\s()]", "");
        if (!rawHkid.matches("^[A-Z]{1,2}[0-9]{6}[0-9A]$")) {
            model.addAttribute("error", "Invalid HKID format. Example: A123456(7) or A1234567.");
            model.addAttribute("fullName", trimmedName);
            model.addAttribute("hkid", trimmedHkid);
            model.addAttribute("phone", trimmedPhone);
            model.addAttribute("email", normalizedEmail);
            return "identity/register";
        }

        String normalizedHkid = rawHkid.substring(0, rawHkid.length() - 1)
                + "(" + rawHkid.charAt(rawHkid.length() - 1) + ")";

        if (accountRepository.existsByEmail(normalizedEmail)) {
            model.addAttribute("error", "This email address is already registered.");
            model.addAttribute("fullName", trimmedName);
            model.addAttribute("hkid", normalizedHkid);
            model.addAttribute("phone", trimmedPhone);
            model.addAttribute("email", normalizedEmail);
            return "identity/register";
        }

        if (accountRepository.existsByHkid(normalizedHkid) || accountRepository.existsByHkid(rawHkid)) {
            model.addAttribute("error", "This HKID is already registered.");
            model.addAttribute("fullName", trimmedName);
            model.addAttribute("hkid", normalizedHkid);
            model.addAttribute("phone", trimmedPhone);
            model.addAttribute("email", normalizedEmail);
            return "identity/register";
        }

        String rawCode = String.format("%06d", RANDOM.nextInt(1_000_000));

        Account account = new Account();
        account.setEmail(normalizedEmail);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole("MEMBER");
        account.setFullName(trimmedName);
        account.setHkid(normalizedHkid);
        account.setPhone(trimmedPhone);
        account.setVerifiedAt(null);
        account.setVerificationCodeHash(passwordEncoder.encode(rawCode));

        accountRepository.save(account);

        emailNotificationService.sendRegistrationOtpEmail(normalizedEmail, trimmedName, rawCode);

        String encodedEmail = UriUtils.encodeQueryParam(normalizedEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-email?email=" + encodedEmail;
    }

    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "identity/verify-email";
    }

    @PostMapping("/verify-email")
    public String handleVerifyEmail(@RequestParam String email,
                                    @RequestParam String code,
                                    Model model) {
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        String trimmedCode = code.strip();

        Optional<Account> optAccount = accountRepository.findByEmail(normalizedEmail);
        if (optAccount.isEmpty()) {
            model.addAttribute("error", "Invalid or expired code.");
            model.addAttribute("email", normalizedEmail);
            return "identity/verify-email";
        }

        Account account = optAccount.get();
        if (account.getVerifiedAt() != null
                || account.getVerificationCodeHash() == null
                || !passwordEncoder.matches(trimmedCode, account.getVerificationCodeHash())) {
            model.addAttribute("error", "Invalid or expired code.");
            model.addAttribute("email", normalizedEmail);
            return "identity/verify-email";
        }
        
        account.setVerifiedAt(LocalDateTime.now(HKT));
        account.setVerificationCodeHash(null);
        accountRepository.save(account);

        return "redirect:/login?verified=true";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        return "identity/login";
    }

    @GetMapping("/profile")
    public String profilePage(Principal principal, Model model) {
        Account account = accountRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Account not found"));
        model.addAttribute("account", account);
        return "identity/profile";
    }

    @PostMapping(value = "/profile", params = "action=info")
    public String updateProfileInfo(Principal principal,
                                    @RequestParam String fullName,
                                    @RequestParam String phone,
                                    RedirectAttributes redirectAttributes) {
        String trimmedName = fullName.strip();
        String trimmedPhone = phone.strip();

        if (trimmedName.isEmpty() || trimmedPhone.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Full name and telephone number cannot be empty.");
            return "redirect:/profile";
        }

        if (!trimmedPhone.matches("^[0-9]{8}$")) {
            redirectAttributes.addFlashAttribute("error", "Telephone number must be exactly 8 digits.");
            return "redirect:/profile";
        }

        Account account = accountRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        account.setFullName(trimmedName);
        account.setPhone(trimmedPhone);
        accountRepository.save(account);

        redirectAttributes.addFlashAttribute("success", "Your profile information has been updated.");
        return "redirect:/profile";
    }

    @PostMapping(value = "/profile", params = "action=password")
    public String updatePassword(Principal principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        Account account = accountRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        if (!passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("passwordError", "Current password is incorrect.");
            return "redirect:/profile";
        }
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("passwordError", "New password must be at least 6 characters.");
            return "redirect:/profile";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("passwordError", "New password and confirmation do not match.");
            return "redirect:/profile";
        }
        if (newPassword.equals(currentPassword)) {
            redirectAttributes.addFlashAttribute("passwordError", "New password must be different from your current password.");
            return "redirect:/profile";
        }

        account.setPasswordHash(passwordEncoder.encode(newPassword));
        accountRepository.save(account);

        redirectAttributes.addFlashAttribute("passwordSuccess", "Your password has been updated successfully.");
        return "redirect:/profile";
    }

    @GetMapping("/signed-in")
    public String signedIn(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin/admissions" : "redirect:/application";
    }
}