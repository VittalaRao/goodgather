package com.goodgather.goodgather.membership;

import com.goodgather.goodgather.points.PointsTransaction;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "memberships")
public class Membership {

    @Id
    private String id;

    private String customerEmail;
    private String loyaltyProgramId;
    private int pointsBalance;
    private Instant joinedAt;

    private String merchantCustomerName;
    private String customerNote;

    private List<PointsTransaction> transactions = new ArrayList<>();

    public Membership() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getLoyaltyProgramId() {
        return loyaltyProgramId;
    }

    public void setLoyaltyProgramId(String loyaltyProgramId) {
        this.loyaltyProgramId = loyaltyProgramId;
    }

    public int getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(int pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    public String getMerchantCustomerName() { return merchantCustomerName; }
    public void setMerchantCustomerName(String merchantCustomerName) { this.merchantCustomerName = merchantCustomerName; }
    public String getCustomerNote() { return customerNote; }
    public void setCustomerNote(String customerNote) { this.customerNote = customerNote; }

    public List<PointsTransaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<PointsTransaction> transactions) {
        this.transactions = transactions;
    }
}