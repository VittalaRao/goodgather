package com.goodgather.goodgather.merchant;

import com.goodgather.goodgather.points.PointsService;
import com.goodgather.goodgather.user.User;
import com.goodgather.goodgather.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MerchantRedemptionController {

    private final UserRepository userRepository;
    private final PointsService pointsService;

    public MerchantRedemptionController(
            UserRepository userRepository,
            PointsService pointsService) {
        this.userRepository = userRepository;
        this.pointsService = pointsService;
    }

    @GetMapping("/merchant/redemptions")
    public String showRedemptionForm() {
        return "merchant-redemptions";
    }

    @PostMapping("/merchant/redemptions")
    public String redeemReward(
            Authentication authentication,
            @RequestParam("customerEmail") String customerEmail,
            RedirectAttributes redirectAttributes) {

        User merchantUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.FORBIDDEN));

        String merchantId = merchantUser.getMerchantId();

        if (merchantId == null || merchantId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        try {
            String reward = pointsService.redeemReward(
                    merchantId, customerEmail);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Reward redeemed successfully: " + reward);

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/merchant/redemptions";
    }
}