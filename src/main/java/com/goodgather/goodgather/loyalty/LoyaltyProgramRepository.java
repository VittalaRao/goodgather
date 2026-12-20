package com.goodgather.goodgather.loyalty; // Use the same package as LoyaltyProgram

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LoyaltyProgramRepository
        extends MongoRepository<LoyaltyProgram, String> {

    Optional<LoyaltyProgram> findByMerchantId(String merchantId);
}