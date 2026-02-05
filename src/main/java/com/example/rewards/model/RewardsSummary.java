package com.example.rewards.model;

import java.util.List;

public class RewardsSummary {
    private final String customerId;
    private final List<MonthlyReward> monthlyRewards;
    private final int totalPoints;

    public RewardsSummary(String customerId, List<MonthlyReward> monthlyRewards, int totalPoints) {
        this.customerId = customerId;
        this.monthlyRewards = monthlyRewards;
        this.totalPoints = totalPoints;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<MonthlyReward> getMonthlyRewards() {
        return monthlyRewards;
    }

    public int getTotalPoints() {
        return totalPoints;
    }
}
