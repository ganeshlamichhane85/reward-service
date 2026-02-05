package com.example.rewards.service;

import com.example.rewards.model.RewardsSummary;
import com.example.rewards.model.Transaction;
import com.example.rewards.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    private Clock fixedClock;
    private RewardsService rewardsService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(
                Instant.parse("2024-03-15T10:00:00Z"),
                ZoneId.systemDefault()
        );

        rewardsService = new RewardsService(
                transactionRepository,
                new RewardCalculator(),
                fixedClock
        );
    }

    @Test
    void getRewardsForCustomer_lastThreeMonthsOnly() {
        Transaction janTx = transaction("cust1", LocalDate.of(2024, 1, 10), "120");
        Transaction febTx = transaction("cust1", LocalDate.of(2024, 2, 5), "75");
        Transaction oldTx = transaction("cust1", LocalDate.of(2023, 11, 20), "200");

        when(transactionRepository.findByCustomerId("cust1"))
                .thenReturn(List.of(janTx, febTx, oldTx));

        RewardsSummary summary = rewardsService.getRewardsForCustomer("cust1");

        assertEquals("cust1", summary.getCustomerId());
        assertEquals(2, summary.getMonthlyRewards().size());
        assertEquals(115, summary.getTotalPoints());
    }

    @Test
    void getRewardsForCustomer_bySpecificMonth() {
        Transaction janTx = transaction("cust1", LocalDate.of(2024, 1, 12), "120");
        Transaction febTx = transaction("cust1", LocalDate.of(2024, 2, 10), "75");

        when(transactionRepository.findByCustomerId("cust1"))
                .thenReturn(List.of(janTx, febTx));

        RewardsSummary summary =
                rewardsService.getRewardsForCustomer("cust1", YearMonth.of(2024, 1));

        assertEquals(1, summary.getMonthlyRewards().size());
        assertEquals(90, summary.getTotalPoints());
    }

    @Test
    void getRewardsForAllCustomers_groupsByCustomer() {
        Transaction t1 = transaction("cust1", LocalDate.of(2024, 3, 1), "100");
        Transaction t2 = transaction("cust2", LocalDate.of(2024, 3, 5), "120");

        when(transactionRepository.findAll())
                .thenReturn(List.of(t1, t2));

        List<RewardsSummary> summaries =
                rewardsService.getRewardsForAllCustomers();

        assertEquals(2, summaries.size());
    }

    private Transaction transaction(String customerId, LocalDate date, String amount) {
        return new Transaction(
                "tx1",
                customerId,
                new BigDecimal(amount),
                date
        );
    }
}
