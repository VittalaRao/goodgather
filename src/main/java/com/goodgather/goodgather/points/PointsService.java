package com.goodgather.goodgather.points;

import com.goodgather.goodgather.loyalty.LoyaltyProgram;
import com.goodgather.goodgather.loyalty.LoyaltyProgramRepository;
import com.goodgather.goodgather.membership.Membership;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class PointsService {

    private final LoyaltyProgramRepository programRepository;
    private final MongoTemplate mongoTemplate;

    public PointsService(
            LoyaltyProgramRepository programRepository,
            MongoTemplate mongoTemplate) {
        this.programRepository = programRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public int awardPoints(
            String merchantId,
            String customerEmail,
            BigDecimal purchaseAmount) {

        if (purchaseAmount == null || purchaseAmount.signum() <= 0
                || customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Enter a customer email and a positive purchase amount.");
        }

        LoyaltyProgram program = programRepository
                .findByMerchantId(merchantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loyalty program not found."));

        if (!program.isActive() || program.getPointsPer100Rupees() < 1) {
            throw new IllegalArgumentException(
                    "The loyalty program is not active or has an invalid rate.");
        }

        int points;

        try {
            points = purchaseAmount
                    .divideToIntegralValue(BigDecimal.valueOf(100))
                    .multiply(BigDecimal.valueOf(program.getPointsPer100Rupees()))
                    .intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Purchase amount is too large.");
        }

        if (points < 1) {
            throw new IllegalArgumentException(
                    "Purchase must earn at least one point.");
        }

        String email = customerEmail.trim().toLowerCase(Locale.ROOT);

        Query lookup = Query.query(
                Criteria.where("customerEmail").is(email)
                        .and("loyaltyProgramId").is(program.getId()));

        Membership membership = mongoTemplate.findOne(lookup, Membership.class);

        if (membership == null) {
            throw new IllegalArgumentException(
                    "This customer has not joined your program.");
        }

        PointsTransaction transaction = new PointsTransaction();
        transaction.setId(UUID.randomUUID().toString());
        transaction.setMembershipId(membership.getId());
        transaction.setType("EARNED");
        transaction.setPoints(points);
        transaction.setDescription("Purchase of ₹" + purchaseAmount.toPlainString());
        transaction.setCreatedAt(Instant.now());

        Query updateQuery = Query.query(
                Criteria.where("id").is(membership.getId())
                        .and("loyaltyProgramId").is(program.getId())
                        .and("pointsBalance").gte(0)
                        .lte(Integer.MAX_VALUE - points));

        Update update = new Update()
                .inc("pointsBalance", points)
                .push("transactions", transaction);

        Membership updated = mongoTemplate.findAndModify(
                updateQuery,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Membership.class);

        if (updated == null) {
            throw new IllegalArgumentException(
                    "Could not update the membership balance.");
        }

        return points;
    }
    public String redeemReward(String merchantId, String customerEmail) {

        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("Enter a customer email.");
        }

        LoyaltyProgram program = programRepository
                .findByMerchantId(merchantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loyalty program not found."));

        if (!program.isActive() || program.getPointsRequired() < 1) {
            throw new IllegalArgumentException(
                    "The reward is currently unavailable.");
        }

        String email = customerEmail.trim().toLowerCase(Locale.ROOT);

        Query lookup = Query.query(
                Criteria.where("customerEmail").is(email)
                        .and("loyaltyProgramId").is(program.getId()));

        Membership membership = mongoTemplate.findOne(lookup, Membership.class);

        if (membership == null) {
            throw new IllegalArgumentException(
                    "This customer has not joined your program.");
        }

        int cost = program.getPointsRequired();

        PointsTransaction transaction = new PointsTransaction();
        transaction.setId(UUID.randomUUID().toString());
        transaction.setMembershipId(membership.getId());
        transaction.setType("REDEEMED");
        transaction.setPoints(cost);
        transaction.setDescription(program.getRewardName());
        transaction.setCreatedAt(Instant.now());

        Query updateQuery = Query.query(
                Criteria.where("id").is(membership.getId())
                        .and("loyaltyProgramId").is(program.getId())
                        .and("pointsBalance").gte(cost));

        Update update = new Update()
                .inc("pointsBalance", -cost)
                .push("transactions", transaction);

        Membership updated = mongoTemplate.findAndModify(
                updateQuery,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Membership.class);

        if (updated == null) {
            throw new IllegalArgumentException(
                    "Customer does not have enough points or membership is unavailable.");
        }

        return program.getRewardName();
    }
}