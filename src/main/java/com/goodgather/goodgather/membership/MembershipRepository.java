package com.goodgather.goodgather.membership;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MembershipRepository extends MongoRepository<Membership, String> {

    List<Membership> findByCustomerEmail(String customerEmail);

    boolean existsByCustomerEmailAndLoyaltyProgramId(
            String customerEmail,
            String loyaltyProgramId
    );

    List<Membership> findByLoyaltyProgramId(String loyaltyProgramId);
}