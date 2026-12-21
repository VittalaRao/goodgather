package com.goodgather.goodgather.merchant; // Match your package

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/merchants")
public class MerchantController {

    private final MerchantRepository merchantRepository;

    public MerchantController(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @GetMapping
    public String showMerchants(Model model) {
        model.addAttribute("merchant", new Merchant());
        model.addAttribute("merchants", merchantRepository.findAll());
        return "merchants";
    }

    @PostMapping("/{id}/update")
    public String updateMerchant(
            @org.springframework.web.bind.annotation.PathVariable String id,
            @org.springframework.web.bind.annotation.RequestParam String name,
            @org.springframework.web.bind.annotation.RequestParam String category,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Merchant saved = merchantRepository.findById(id).orElse(null);
        if (saved == null || name.isBlank() || category.isBlank()
                || name.trim().length() > 100 || category.trim().length() > 80) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Business was not found or a field was left blank.");
            return "redirect:/merchants";
        }
        saved.setName(name.trim());
        saved.setCategory(category.trim());
        merchantRepository.save(saved);
        redirectAttributes.addFlashAttribute("successMessage", "Business details updated.");
        return "redirect:/merchants";
    }
    @PostMapping
    public String saveMerchant(@ModelAttribute("merchant") Merchant merchant) {
        merchantRepository.save(merchant);
        return "redirect:/merchants";
    }
}