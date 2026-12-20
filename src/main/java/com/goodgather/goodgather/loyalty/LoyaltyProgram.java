package com.goodgather.goodgather.loyalty; // Match your base package, then add .loyalty

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "loyalty_programs")
public class LoyaltyProgram {

    @Id
    private String id;

    private String merchantId;
    private int pointsPer100Rupees;
    private String rewardName;
    private int pointsRequired;
    private boolean active;

    public LoyaltyProgram() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public int getPointsPer100Rupees() {
        return pointsPer100Rupees;
    }

    public void setPointsPer100Rupees(int pointsPer100Rupees) {
        this.pointsPer100Rupees = pointsPer100Rupees;
    }

    public String getRewardName() {
        return rewardName;
    }

    public void setRewardName(String rewardName) {
        this.rewardName = rewardName;
    }

    public int getPointsRequired() {
        return pointsRequired;
    }

    public void setPointsRequired(int pointsRequired) {
        this.pointsRequired = pointsRequired;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}