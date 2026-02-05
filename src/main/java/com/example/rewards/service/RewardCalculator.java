package com.example.rewards.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class RewardCalculator {

    public int calculatePoints(BigDecimal amount) {
        if (amount == null) {
            return 0;
        }
        if (amount.signum() <= 0) {
            return 0;
        }

        int dollars = amount.setScale(0, RoundingMode.DOWN).intValue();
        int points;
        if (dollars > 100) {
            points = (dollars - 100) * 2 + 50;
        } else if (dollars > 50) {
            points = dollars - 50;
        } else {
            points = 0;
        }
        return points;
    }
}
