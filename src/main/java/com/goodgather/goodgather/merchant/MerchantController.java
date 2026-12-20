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

    @PostMapping
    public String saveMerchant(@ModelAttribute("merchant") Merchant merchant) {
        merchantRepository.save(merchant);
        return "redirect:/merchants";
    }
}