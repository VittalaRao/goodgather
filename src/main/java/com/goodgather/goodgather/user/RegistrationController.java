package com.goodgather.goodgather.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping
    public String registerUser(
            @ModelAttribute RegistrationForm registrationForm,
            RedirectAttributes redirectAttributes) {

        String email = registrationForm.getEmail().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "An account with this email already exists.");
            return "redirect:/register";
        }

        User user = new User();
        user.setName(registrationForm.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(registrationForm.getPassword()));
        user.setRole("CUSTOMER");

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Account created. You can now sign in.");
        return "redirect:/login";
    }
}