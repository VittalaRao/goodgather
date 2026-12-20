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

import java.math.BigDecimal;

@Controller
public class MerchantPurchaseController {

    private final UserRepository userRepository;
    private final PointsService pointsService;

    public MerchantPurchaseController(
            UserRepository userRepository,
            PointsService pointsService) {
        this.userRepository = userRepository;
        this.pointsService = pointsService;
    }

    @GetMapping("/merchant/purchases")
    public String showPurchaseForm() {
        return "merchant-purchases";
    }

    @PostMapping("/merchant/purchases")
    public String recordPurchase(
            Authentication authentication,
            @RequestParam("customerEmail") String customerEmail,
            @RequestParam("purchaseAmount") String purchaseAmount,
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
            if (!purchaseAmount.matches("\\d{1,9}(\\.\\d{1,2})?")) {
                throw new IllegalArgumentException(
                        "Enter a valid purchase amount.");
            }

            BigDecimal amount = new BigDecimal(purchaseAmount);

            int points = pointsService.awardPoints(
                    merchantId, customerEmail, amount);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    points + " points awarded successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/merchant/purchases";
    }
}