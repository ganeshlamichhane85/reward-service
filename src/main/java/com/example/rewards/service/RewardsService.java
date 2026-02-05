package com.example.rewards.service;

import com.example.rewards.model.MonthlyReward;
import com.example.rewards.model.RewardsSummary;
import com.example.rewards.model.Transaction;
import com.example.rewards.repository.TransactionRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RewardsService {
    private static final Logger log = LoggerFactory.getLogger(RewardsService.class);

    private final TransactionRepository transactionRepository;
    private final RewardCalculator rewardCalculator;
    private final Clock clock;

    public RewardsService(TransactionRepository transactionRepository, RewardCalculator rewardCalculator, Clock clock) {
        this.transactionRepository = transactionRepository;
        this.rewardCalculator = rewardCalculator;
        this.clock = clock;
    }

    public List<RewardsSummary> getRewardsForAllCustomers() {
        log.info("Calculating rewards for all customers (last 3 months)");
        List<Transaction> recent = filterToLastThreeMonths(transactionRepository.findAll());
        Map<String, List<Transaction>> byCustomer = recent.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(Transaction::getCustomerId, LinkedHashMap::new, Collectors.toList()));

        return byCustomer.entrySet().stream()
            .map(e -> buildSummary(e.getKey(), e.getValue()))
            .collect(Collectors.toList());
    }

    public RewardsSummary getRewardsForCustomer(String customerId) {
        log.info("Calculating rewards for customer {} (last 3 months)", customerId);
        List<Transaction> tx = filterToLastThreeMonths(transactionRepository.findByCustomerId(customerId));
        return buildSummary(customerId, tx);
    }

    public RewardsSummary getRewardsForCustomer(String customerId, YearMonth month) {
        log.info("Calculating rewards for customer {} for month {}", customerId, month);
        if (month == null) return getRewardsForCustomer(customerId);
        List<Transaction> tx = transactionRepository.findByCustomerId(customerId);
        List<Transaction> filtered = tx.stream().filter(t -> YearMonth.from(t.getDate()).equals(month)).collect(Collectors.toList());
        return buildSummary(customerId, filtered);
    }

    public List<Transaction> getTransactions() {
        return filterToLastThreeMonths(transactionRepository.findAll());
    }

    private RewardsSummary buildSummary(String customerId, List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return new RewardsSummary(customerId, List.of(), 0);
        }

        Map<YearMonth, Integer> pointsByMonth = transactions.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(t -> YearMonth.from(t.getDate()), LinkedHashMap::new,
                Collectors.summingInt(t -> rewardCalculator.calculatePoints(t.getAmount()))));

        List<MonthlyReward> monthlyRewards = pointsByMonth.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> new MonthlyReward(e.getKey().toString(), e.getValue()))
            .collect(Collectors.toList());

        int total = monthlyRewards.stream().mapToInt(MonthlyReward::getPoints).sum();
        log.info("Built summary for customer {} -> months: {}, totalPoints: {}", customerId, monthlyRewards.size(), total);
        return new RewardsSummary(customerId, monthlyRewards, total);
    }

    private List<Transaction> filterToLastThreeMonths(List<Transaction> transactions) {
        if (transactions == null) return List.of();
        YearMonth now = YearMonth.now(clock);
        YearMonth start = now.minusMonths(2);
        LocalDate startDate = start.atDay(1);
        LocalDate endDate = now.atEndOfMonth();

        return transactions.stream()
            .filter(Objects::nonNull)
            .filter(tx -> !tx.getDate().isBefore(startDate) && !tx.getDate().isAfter(endDate))
            .collect(Collectors.toList());
    }
}
