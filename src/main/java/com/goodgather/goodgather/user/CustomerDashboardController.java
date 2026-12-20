package com.goodgather.goodgather.user;

import com.goodgather.goodgather.loyalty.LoyaltyProgram;
import com.goodgather.goodgather.loyalty.LoyaltyProgramRepository;
import com.goodgather.goodgather.membership.Membership;
import com.goodgather.goodgather.membership.MembershipRepository;
import com.goodgather.goodgather.merchant.Merchant;
import com.goodgather.goodgather.merchant.MerchantRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CustomerDashboardController {

    private final MembershipRepository membershipRepository;
    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final MerchantRepository merchantRepository;

    public CustomerDashboardController(
            MembershipRepository membershipRepository,
            LoyaltyProgramRepository loyaltyProgramRepository,
            MerchantRepository merchantRepository) {
        this.membershipRepository = membershipRepository;
        this.loyaltyProgramRepository = loyaltyProgramRepository;
        this.merchantRepository = merchantRepository;
    }

    @GetMapping("/customer/dashboard")
    public String showDashboard(Authentication authentication, Model model) {
        String customerEmail = authentication.getName();
        List<Membership> memberships =
                membershipRepository.findByCustomerEmail(customerEmail);

        Map<String, LoyaltyProgram> programsById = new HashMap<>();
        Map<String, String> merchantNamesByProgramId = new HashMap<>();

        for (Membership membership : memberships) {
            loyaltyProgramRepository.findById(membership.getLoyaltyProgramId())
                    .ifPresent(program -> {
                        programsById.put(program.getId(), program);

                        merchantRepository.findById(program.getMerchantId())
                                .map(Merchant::getName)
                                .ifPresent(name ->
                                        merchantNamesByProgramId.put(program.getId(), name));
                    });
        }

        model.addAttribute("email", customerEmail);
        model.addAttribute("memberships", memberships);
        model.addAttribute("programsById", programsById);
        model.addAttribute("merchantNamesByProgramId", merchantNamesByProgramId);

        return "customer-dashboard";
    }
}