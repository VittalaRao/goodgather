package com.goodgather.goodgather.membership;

import com.goodgather.goodgather.loyalty.LoyaltyProgram;
import com.goodgather.goodgather.loyalty.LoyaltyProgramRepository;
import com.goodgather.goodgather.merchant.Merchant;
import com.goodgather.goodgather.merchant.MerchantRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CustomerMembershipController {

    private final MembershipRepository membershipRepository;
    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final MerchantRepository merchantRepository;

    public CustomerMembershipController(
            MembershipRepository membershipRepository,
            LoyaltyProgramRepository loyaltyProgramRepository,
            MerchantRepository merchantRepository) {
        this.membershipRepository = membershipRepository;
        this.loyaltyProgramRepository = loyaltyProgramRepository;
        this.merchantRepository = merchantRepository;
    }

    @GetMapping("/customer/programs")
    public String showPrograms(Model model) {
        List<LoyaltyProgram> programs = loyaltyProgramRepository.findAll();
        Map<String, String> merchantNames = new HashMap<>();

        for (LoyaltyProgram program : programs) {
            merchantRepository.findById(program.getMerchantId())
                    .map(Merchant::getName)
                    .ifPresent(name -> merchantNames.put(program.getMerchantId(), name));
        }

        model.addAttribute("programs", programs);
        model.addAttribute("merchantNames", merchantNames);
        return "customer-programs";
    }

    @PostMapping("/customer/programs/{programId}/join")
    public String joinProgram(
            @PathVariable String programId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String customerEmail = authentication.getName();

        if (loyaltyProgramRepository.findById(programId).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "That program could not be found.");
            return "redirect:/customer/programs";
        }

        if (membershipRepository.existsByCustomerEmailAndLoyaltyProgramId(
                customerEmail, programId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You have already joined this program.");
            return "redirect:/customer/programs";
        }

        Membership membership = new Membership();
        membership.setCustomerEmail(customerEmail);
        membership.setLoyaltyProgramId(programId);
        membership.setPointsBalance(0);
        membership.setJoinedAt(Instant.now());

        membershipRepository.save(membership);

        redirectAttributes.addFlashAttribute("successMessage", "You joined the loyalty program.");
        return "redirect:/customer/programs";
    }
}