package com.ebanx.mywallet.functional.events;

import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.model.entity.EventEntity;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class EventsFunctionalTest {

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
    void shouldMakeDepositToNewAccountAndPersistInDatabase() throws Exception {
        String destination = "100";
        long depositAmount = 20L;

        String requestBody = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(destination, depositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination.id")
                        .value(destination))
                .andExpect(jsonPath("$.destination.balance")
                        .value(depositAmount))
                .andExpect(jsonPath("$.origin").doesNotExist());

        Optional<AccountEntity> accountOpt =
                accountRepository.findById(destination);
        assertTrue(accountOpt.isPresent());
        assertEquals(destination, accountOpt.get().getId());

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(1, events.size());
        EventEntity savedEvent = events.getFirst();
        assertEquals(destination, savedEvent.getAccount().getId());
        assertEquals(depositAmount, savedEvent.getAmount());
    }

    @Test
    void shouldMakeDepositToExistingAccountAndPersistInDatabase() throws Exception {
        String destination = "100";
        long firstDepositAmount = 20L;
        long secondDepositAmount = 10L;
        long expectedFinalBalance = 30L;

        String firstRequestBody = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(destination, firstDepositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstRequestBody))
                .andExpect(status().isCreated());

        String secondRequestBody = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(destination, secondDepositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondRequestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination.id")
                        .value(destination))
                .andExpect(jsonPath("$.destination.balance")
                        .value(expectedFinalBalance))
                .andExpect(jsonPath("$.origin").doesNotExist());

        Optional<AccountEntity> accountOpt =
                accountRepository.findById(destination);
        assertTrue(accountOpt.isPresent());
        assertEquals(destination, accountOpt.get().getId());

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(2, events.size());

        long totalBalanceInDb = events.stream()
                .filter(event -> destination
                        .equals(event.getAccount().getId()))
                .mapToLong(EventEntity::getAmount)
                .sum();
        assertEquals(expectedFinalBalance, totalBalanceInDb);
    }

    @Test
    void shouldWithdrawFromExistingAccountAndPersistInDatabase() throws Exception {
        String origin = "100";
        long depositAmount = 20L;
        long withdrawalAmount = 15L;
        long expectedFinalBalance = 5L;

        String depositRequestBody = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(origin, depositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequestBody))
                .andExpect(status().isCreated());

        String withdrawalRequestBody = """
                {
                    "type": "withdrawal",
                    "origin": "%s",
                    "amount": %d
                }
                """.formatted(origin, withdrawalAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(withdrawalRequestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origin.id")
                        .value(origin))
                .andExpect(jsonPath("$.origin.balance")
                        .value(expectedFinalBalance))
                .andExpect(jsonPath("$.destination")
                        .doesNotExist());

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(2, events.size());

        long totalBalanceInDb = events.stream()
                .filter(event -> origin.equals(event.getAccount().getId()))
                .mapToLong(EventEntity::getAmount)
                .sum();
        assertEquals(expectedFinalBalance, totalBalanceInDb);
    }

    @Test
    void shouldReturnNotFoundWhenWithdrawingFromNonExistingAccount() throws Exception {
        String origin = "999";
        long withdrawalAmount = 15L;

        String withdrawalRequestBody = """
                {
                    "type": "withdrawal",
                    "origin": "%s",
                    "amount": %d
                }
                """.formatted(origin, withdrawalAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(withdrawalRequestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$").value(0));
    }

    @Test
    void shouldTransferBetweenExistingAccountsAndPersistInDatabase() throws Exception {
        String origin = "100";
        String destination = "200";
        long originDepositAmount = 20L;
        long destinationDepositAmount = 10L;
        long transferAmount = 15L;
        long expectedOriginBalance = 5L;
        long expectedDestinationBalance = 25L;

        String depositOriginRequest = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(origin, originDepositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositOriginRequest))
                .andExpect(status().isCreated());

        String depositDestinationRequest = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(destination, destinationDepositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositDestinationRequest))
                .andExpect(status().isCreated());

        String transferRequest = """
                {
                    "type": "transfer",
                    "origin": "%s",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(origin, destination, transferAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origin.id").value(origin))
                .andExpect(jsonPath("$.origin.balance").value(expectedOriginBalance))
                .andExpect(jsonPath("$.destination.id").value(destination))
                .andExpect(jsonPath("$.destination.balance").value(expectedDestinationBalance));

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(4, events.size());

        long originBalanceFromDB = events.stream()
                .filter(event -> origin.equals(event.getAccount().getId()))
                .mapToLong(EventEntity::getAmount)
                .sum();
        assertEquals(expectedOriginBalance, originBalanceFromDB);

        long destinationBalanceInDb = events.stream()
                .filter(event -> destination.equals(event.getAccount().getId()))
                .mapToLong(EventEntity::getAmount)
                .sum();
        assertEquals(expectedDestinationBalance, destinationBalanceInDb);
    }

    @Test
    void shouldReturnNotFoundWhenTransferringFromNonExistingAccount() throws Exception {
        String origin = "999";
        String destination = "100";
        long transferAmount = 15L;

        String transferRequest = """
                {
                    "type": "transfer",
                    "origin": "%s",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(origin, destination, transferAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$").value(0));
    }

    @Test
    void shouldGetBalanceAndNotChangeState() throws Exception {
        String accountId = "100";
        long depositAmount = 20L;

        String depositRequest = """
                {
                    "type": "deposit",
                    "destination": "%s",
                    "amount": %d
                }
                """.formatted(accountId, depositAmount);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/balance")
                        .param("account_id", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(depositAmount));

        Optional<AccountEntity> optionalAccount =
                accountRepository.findById(accountId);
        assertTrue(optionalAccount.isPresent());

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(1, events.size());
        assertEquals(accountId, events.getFirst().getAccount().getId());
        assertEquals(depositAmount, events.getFirst().getAmount());
    }
}
