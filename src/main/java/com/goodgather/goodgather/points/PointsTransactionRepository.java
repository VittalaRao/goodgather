package com.goodgather.goodgather.points;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PointsTransactionRepository
        extends MongoRepository<PointsTransaction, String> {

    List<PointsTransaction> findByMembershipIdOrderByCreatedAtDesc(String membershipId);
}