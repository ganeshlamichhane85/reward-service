package com.example.rewards.web;

import com.example.rewards.model.RewardsSummary;
import com.example.rewards.model.Transaction;
import com.example.rewards.service.RewardsService;
import java.time.YearMonth;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class RewardsController {
    private final RewardsService rewardsService;

    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    @GetMapping("/rewards")
    public List<RewardsSummary> getRewardsForAllCustomers() {
        return rewardsService.getRewardsForAllCustomers();
    }

    @GetMapping("/rewards/{customerId}")
    public RewardsSummary getRewardsForCustomer(
        @PathVariable String customerId,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        if (month == null) {
            return rewardsService.getRewardsForCustomer(customerId);
        }
        return rewardsService.getRewardsForCustomer(customerId, month);
    }

    @GetMapping("/transactions")
    public List<Transaction> getTransactions() {
        return rewardsService.getTransactions();
    }
}
