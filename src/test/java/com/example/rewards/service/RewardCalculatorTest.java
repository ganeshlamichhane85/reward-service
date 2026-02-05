package com.example.rewards.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RewardCalculatorTest {

    private final RewardCalculator rewardCalculator = new RewardCalculator();

    @Test
    void returnsZeroForInvalidAmount() {
        assertEquals(0, rewardCalculator.calculatePoints(null));
        assertEquals(0, rewardCalculator.calculatePoints(BigDecimal.ZERO));
    }

    @Test
    void calculatesPointsBetween50And100() {
        // 75 -> 25 points
        int points = rewardCalculator.calculatePoints(new BigDecimal("75"));
        assertEquals(25, points);
    }

    @Test
    void calculatesPointsAbove100() {
        // 120 -> (120 - 100) * 2 + 50 = 90
        int points = rewardCalculator.calculatePoints(new BigDecimal("120"));
        assertEquals(90, points);
    }
}
