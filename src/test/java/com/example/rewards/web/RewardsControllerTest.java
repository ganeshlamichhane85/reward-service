package com.example.rewards.web;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.rewards.model.MonthlyReward;
import com.example.rewards.model.RewardsSummary;
import com.example.rewards.model.Transaction;
import com.example.rewards.service.RewardsService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RewardsController.class)
class RewardsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RewardsService rewardsService;

    @Test
    void getRewardsForAllCustomers() throws Exception {
        Mockito.when(rewardsService.getRewardsForAllCustomers())
            .thenReturn(List.of(rewardsSummary("cust1", "2024-01", 10)));

        mockMvc.perform(get("/api/rewards"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(rewardsService).getRewardsForAllCustomers();
    }

    @Test
    void getRewardsForCustomerWithoutMonth() throws Exception {
        Mockito.when(rewardsService.getRewardsForCustomer("cust1"))
            .thenReturn(rewardsSummary("cust1", "2024-01", 10));

        mockMvc.perform(get("/api/rewards/{customerId}", "cust1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(rewardsService).getRewardsForCustomer("cust1");
    }

    @Test
    void getRewardsForCustomerWithMonth() throws Exception {
        YearMonth month = YearMonth.of(2024, 1);
        Mockito.when(rewardsService.getRewardsForCustomer("cust1", month))
            .thenReturn(rewardsSummary("cust1", "2024-01", 10));

        mockMvc.perform(get("/api/rewards/{customerId}", "cust1").param("month", "2024-01"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(rewardsService).getRewardsForCustomer("cust1", month);
    }

    @Test
    void getTransactions() throws Exception {
        Mockito.when(rewardsService.getTransactions())
            .thenReturn(List.of(transaction("T-1", "cust1")));

        mockMvc.perform(get("/api/transactions"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(rewardsService).getTransactions();
    }

    private static RewardsSummary rewardsSummary(String customerId, String month, int points) {
        return new RewardsSummary(customerId, List.of(new MonthlyReward(month, points)), points);
    }

    private static Transaction transaction(String id, String customerId) {
        return new Transaction(id, customerId, new BigDecimal("10.00"), LocalDate.of(2024, 1, 1));
    }
}
