package com.ebanx.mywallet.functional.events;

import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.hikari.maximum-pool-size=50")
public class StressFunctionalTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockMvc.perform(post("/reset"))
                .andExpect(status().isOk());
    }

    @Test
    void testConcurrentFlows() throws Exception {
        int numberOfFlows = 50;
        int threadPoolSize = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadPoolSize);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 1; i <= numberOfFlows; i++) {
            final int flowId = i;
            tasks.add(() -> {
                String accountA = "1" + String.format("%03d", flowId);
                String accountB = "2" + String.format("%03d", flowId);

                String depositARequest = """
                        {
                            "type": "deposit",
                            "destination": "%s",
                            "amount": 100
                        }
                        """.formatted(accountA);
                mockMvc.perform(post("/event")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(depositARequest))
                        .andExpect(status().isCreated());

                String depositBRequest = """
                        {
                            "type": "deposit",
                            "destination": "%s",
                            "amount": 100
                        }
                        """.formatted(accountB);
                mockMvc.perform(post("/event")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(depositBRequest))
                        .andExpect(status().isCreated());

                String withdrawBRequest = """
                        {
                            "type": "withdrawal",
                            "origin": "%s",
                            "amount": 30
                        }
                        """.formatted(accountB);
                mockMvc.perform(post("/event")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(withdrawBRequest))
                        .andExpect(status().isCreated());

                String transferRequest = """
                        {
                            "type": "transfer",
                            "origin": "%s",
                            "destination": "%s",
                            "amount": 50
                        }
                        """.formatted(accountA, accountB);
                mockMvc.perform(post("/event")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(transferRequest))
                        .andExpect(status().isCreated());

                return null;
            });
        }

        List<Future<Void>> futures = executorService.invokeAll(tasks);
        for (Future<Void> future : futures) {
            future.get();
        }
        executorService.shutdown();

        for (int i = 1; i <= numberOfFlows; i++) {
            String accountA = "1" + String.format("%03d", i);
            String accountB = "2" + String.format("%03d", i);

            mockMvc.perform(get("/balance")
                            .param("account_id", accountA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").value(50));

            mockMvc.perform(get("/balance")
                            .param("account_id", accountB))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").value(120));
        }

        long expectedTotalAccounts = numberOfFlows * 2;
        assertEquals(expectedTotalAccounts, accountRepository.count());
    }
}
