package com.goodgather.goodgather.merchant;

import com.goodgather.goodgather.loyalty.LoyaltyProgram;
import com.goodgather.goodgather.loyalty.LoyaltyProgramRepository;
import com.goodgather.goodgather.user.User;
import com.goodgather.goodgather.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MerchantPortalController {

    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;
    private final LoyaltyProgramRepository programRepository;

    public MerchantPortalController(
            UserRepository userRepository,
            MerchantRepository merchantRepository,
            LoyaltyProgramRepository programRepository) {
        this.userRepository = userRepository;
        this.merchantRepository = merchantRepository;
        this.programRepository = programRepository;
    }

    private Merchant requireMerchant(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.FORBIDDEN));

        String merchantId = user.getMerchantId();

        if (merchantId == null || merchantId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @GetMapping({"/merchant/dashboard", "/merchant/program"})
    public String showProgram(Authentication authentication, Model model) {
        Merchant merchant = requireMerchant(authentication);

        model.addAttribute("merchant", merchant);
        model.addAttribute("program",
                programRepository.findByMerchantId(merchant.getId())
                        .orElse(null));

        return "merchant-program";
    }

    @PostMapping("/merchant/program")
    public String saveProgram(
            Authentication authentication,
            @RequestParam String rewardName,
            @RequestParam int pointsPer100Rupees,
            @RequestParam int pointsRequired,
            @RequestParam(defaultValue = "false") boolean active,
            RedirectAttributes redirectAttributes) {

        Merchant merchant = requireMerchant(authentication);

        if (rewardName.isBlank() || pointsPer100Rupees < 1
                || pointsRequired < 1) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Enter a reward name and positive points values.");
            return "redirect:/merchant/program";
        }

        LoyaltyProgram program = programRepository
                .findByMerchantId(merchant.getId())
                .orElseGet(LoyaltyProgram::new);

        program.setMerchantId(merchant.getId());
        program.setRewardName(rewardName.trim());
        program.setPointsPer100Rupees(pointsPer100Rupees);
        program.setPointsRequired(pointsRequired);
        program.setActive(active);

        programRepository.save(program);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Loyalty program saved.");

        return "redirect:/merchant/program";
    }
}