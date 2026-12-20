package com.goodgather.goodgather.loyalty; // Match your base package, then add .loyalty

import com.goodgather.goodgather.merchant.MerchantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/loyalty-programs")
public class LoyaltyProgramController {

    private final LoyaltyProgramRepository programRepository;
    private final MerchantRepository merchantRepository;

    public LoyaltyProgramController(
            LoyaltyProgramRepository programRepository,
            MerchantRepository merchantRepository) {
        this.programRepository = programRepository;
        this.merchantRepository = merchantRepository;
    }

    @GetMapping
    public String showPrograms(
            Model model,
            @RequestParam(name = "saved", required = false) String saved,
            @RequestParam(name = "duplicate", required = false) String duplicate) {

        LoyaltyProgram newProgram = new LoyaltyProgram();
        newProgram.setActive(true);

        model.addAttribute("program", newProgram);
        model.addAttribute("merchants", merchantRepository.findAll());
        model.addAttribute("programs", programRepository.findAll());
        model.addAttribute("saved", saved != null);
        model.addAttribute("duplicate", duplicate != null);

        return "loyalty-programs";
    }

    @PostMapping
    public String saveProgram(@ModelAttribute("program") LoyaltyProgram program) {
        if (programRepository.findByMerchantId(program.getMerchantId()).isPresent()) {
            return "redirect:/loyalty-programs?duplicate";
        }

        programRepository.save(program);
        return "redirect:/loyalty-programs?saved";
    }
}