package com.goodgather.goodgather.merchant; // Use the same package as Merchant

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MerchantRepository extends MongoRepository<Merchant, String> {
}