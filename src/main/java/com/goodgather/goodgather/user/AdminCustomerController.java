package com.goodgather.goodgather.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    private final UserRepository userRepository;

    public AdminCustomerController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String listCustomers(Model model) {
        model.addAttribute("customers", userRepository.findByRole("CUSTOMER"));
        return "admin-customers";
    }

    @PostMapping("/{id}/update")
    public String updateCustomer(
            @PathVariable String id,
            @RequestParam String name,
            RedirectAttributes redirectAttributes) {
        User customer = userRepository.findById(id).orElse(null);
        if (customer == null || !"CUSTOMER".equals(customer.getRole())
                || name == null || name.isBlank() || name.trim().length() > 100) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Customer was not found or the name is blank.");
            return "redirect:/admin/customers";
        }
        customer.setName(name.trim());
        userRepository.save(customer);
        redirectAttributes.addFlashAttribute("successMessage", "Customer details updated.");
        return "redirect:/admin/customers";
    }
}