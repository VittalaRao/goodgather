package com.goodgather.goodgather.user;

import com.goodgather.goodgather.merchant.MerchantRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
@RequestMapping("/admin/merchant-accounts")
public class AdminMerchantAccountController {

    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminMerchantAccountController(
            MerchantRepository merchantRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.merchantRepository = merchantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showMerchantAccountForm(Model model) {
        model.addAttribute("merchants", merchantRepository.findAll());
        model.addAttribute("merchantAccountForm", new MerchantAccountForm());

        return "admin-merchant-accounts";
    }

    @PostMapping
    public String createMerchantAccount(
            @ModelAttribute MerchantAccountForm form,
            RedirectAttributes redirectAttributes) {

        if (form.getName() == null || form.getName().isBlank()
                || form.getEmail() == null || form.getEmail().isBlank()
                || form.getPassword() == null || form.getPassword().isBlank()
                || form.getMerchantId() == null || form.getMerchantId().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please fill in all fields.");

            return "redirect:/admin/merchant-accounts";
        }

        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);

        if (!email.contains("@")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please enter a valid email.");

            return "redirect:/admin/merchant-accounts";
        }

        if (form.getPassword().length() < 8
                || form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Password must have at least 8 characters and at most 72 bytes.");

            return "redirect:/admin/merchant-accounts";
        }

        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "An account with this email already exists.");

            return "redirect:/admin/merchant-accounts";
        }

        if (!merchantRepository.existsById(form.getMerchantId())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "The selected business does not exist.");

            return "redirect:/admin/merchant-accounts";
        }

        User merchantUser = new User();

        merchantUser.setName(form.getName().trim());
        merchantUser.setEmail(email);
        merchantUser.setPassword(passwordEncoder.encode(form.getPassword()));
        merchantUser.setRole("MERCHANT");
        merchantUser.setMerchantId(form.getMerchantId());

        userRepository.save(merchantUser);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Merchant account created successfully.");

        return "redirect:/admin/merchant-accounts";
    }
}