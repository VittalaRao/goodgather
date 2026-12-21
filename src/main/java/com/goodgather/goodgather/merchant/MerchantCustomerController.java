package com.goodgather.goodgather.merchant;

import com.goodgather.goodgather.loyalty.LoyaltyProgram;
import com.goodgather.goodgather.loyalty.LoyaltyProgramRepository;
import com.goodgather.goodgather.membership.Membership;
import com.goodgather.goodgather.membership.MembershipRepository;
import com.goodgather.goodgather.user.User;
import com.goodgather.goodgather.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/merchant/customers")
public class MerchantCustomerController {

    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;
    private final LoyaltyProgramRepository programRepository;
    private final MembershipRepository membershipRepository;

    public MerchantCustomerController(
            UserRepository userRepository,
            MerchantRepository merchantRepository,
            LoyaltyProgramRepository programRepository,
            MembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.merchantRepository = merchantRepository;
        this.programRepository = programRepository;
        this.membershipRepository = membershipRepository;
    }

    private Merchant requireMerchant(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (user.getMerchantId() == null || user.getMerchantId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return merchantRepository.findById(user.getMerchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private LoyaltyProgram requireProgram(Merchant merchant) {
        return programRepository.findByMerchantId(merchant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Create a loyalty program before managing customers."));
    }

    @GetMapping
    public String listCustomers(Authentication authentication, Model model) {
        Merchant merchant = requireMerchant(authentication);
        LoyaltyProgram program = requireProgram(merchant);
        List<MerchantCustomer> customers = new ArrayList<>();
        for (Membership membership : membershipRepository.findByLoyaltyProgramId(program.getId())) {
            User user = userRepository.findByEmail(membership.getCustomerEmail()).orElse(null);
            customers.add(new MerchantCustomer(membership,
                    user == null ? membership.getCustomerEmail() : user.getName()));
        }
        model.addAttribute("merchant", merchant);
        model.addAttribute("customers", customers);
        return "merchant-customers";
    }

    @PostMapping("/{membershipId}/update")
    public String updateCustomer(
            @PathVariable String membershipId,
            Authentication authentication,
            @RequestParam String merchantCustomerName,
            @RequestParam(required = false, defaultValue = "") String customerNote,
            RedirectAttributes redirectAttributes) {
        Merchant merchant = requireMerchant(authentication);
        LoyaltyProgram program = requireProgram(merchant);
        Membership membership = membershipRepository.findById(membershipId).orElse(null);
        if (membership == null || !program.getId().equals(membership.getLoyaltyProgramId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (merchantCustomerName.isBlank() || merchantCustomerName.trim().length() > 100
                || customerNote.length() > 250) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Use a name up to 100 characters and a note up to 250 characters.");
            return "redirect:/merchant/customers";
        }
        membership.setMerchantCustomerName(merchantCustomerName.trim());
        membership.setCustomerNote(customerNote.trim());
        membershipRepository.save(membership);
        redirectAttributes.addFlashAttribute("successMessage",
                "Customer details updated for your business.");
        return "redirect:/merchant/customers";
    }

    public static class MerchantCustomer {
        private final Membership membership;
        private final String accountName;

        public MerchantCustomer(Membership membership, String accountName) {
            this.membership = membership;
            this.accountName = accountName;
        }

        public Membership getMembership() { return membership; }
        public String getAccountName() { return accountName; }
        public String getDisplayName() {
            return membership.getMerchantCustomerName() == null
                    || membership.getMerchantCustomerName().isBlank()
                    ? accountName : membership.getMerchantCustomerName();
        }
    }
}