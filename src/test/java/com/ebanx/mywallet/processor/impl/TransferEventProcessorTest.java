package com.ebanx.mywallet.processor.impl;

import com.ebanx.mywallet.exception.NoBalanceEnoughException;
import com.ebanx.mywallet.model.ennumeration.EventEntityType;
import com.ebanx.mywallet.model.ennumeration.EventRequestType;
import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.model.entity.EventEntity;
import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;

@SpringBootTest(properties = "spring.datasource.hikari.maximum-pool-size=50")
class TransferEventProcessorTest {

    @Autowired
    private TransferEventProcessor transferEventProcessor;

    @MockitoSpyBean
    private AccountRepository accountRepository;

    @MockitoSpyBean
    private EventRepository eventRepository;

    @BeforeEach
    void setUp() {
        eventRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void testTransferHappyPath() {
        String originAccountId = "100";
        String destinationAccountId = "200";
        long originInitialBalance = 50L;
        long destinationInitialBalance = 30L;
        long transferAmount = 15L;

        AccountEntity originAccount =
                accountRepository.save(new AccountEntity(originAccountId, originInitialBalance));
        AccountEntity destinationAccount =
                accountRepository.save(new AccountEntity(destinationAccountId, destinationInitialBalance));

        eventRepository.save(EventEntity.from(
                UUID.randomUUID(),
                EventEntityType.DEPOSIT,
                originAccount,
                originInitialBalance));
        eventRepository.save(EventEntity.from(
                UUID.randomUUID(),
                EventEntityType.DEPOSIT,
                destinationAccount,
                destinationInitialBalance));

        EventRequest eventRequest = EventRequest.builder()
                .type(EventRequestType.TRANSFER)
                .amount(transferAmount)
                .origin(originAccountId)
                .destination(destinationAccountId)
                .build();

        EventResult result = transferEventProcessor.apply(eventRequest);

        assertNotNull(result);
        assertNotNull(result.getOrigin());
        assertNotNull(result.getDestination());

        assertEquals(originAccountId, result.getOrigin().id());
        assertEquals(35L, result.getOrigin().balance());

        assertEquals(destinationAccountId, result.getDestination().id());
        assertEquals(45L, result.getDestination().balance());

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(4, events.size());
    }

    @Test
    void testTransferButNoBalanceEnough() {
        String originAccountId = "100";
        String destinationAccountId = "200";
        long originInitialBalance = 5L;
        long destinationInitialBalance = 30L;
        long transferAmount = 15L;

        AccountEntity originAccount =
                accountRepository.save(new AccountEntity(originAccountId, originInitialBalance));
        AccountEntity destinationAccount =
                accountRepository.save(new AccountEntity(destinationAccountId, destinationInitialBalance));

        eventRepository.save(EventEntity.from(
                UUID.randomUUID(),
                EventEntityType.DEPOSIT,
                originAccount,
                originInitialBalance));
        eventRepository.save(EventEntity.from(
                UUID.randomUUID(),
                EventEntityType.DEPOSIT,
                destinationAccount,
                destinationInitialBalance));

        EventRequest eventRequest = EventRequest.builder()
                .type(EventRequestType.TRANSFER)
                .amount(transferAmount)
                .origin(originAccountId)
                .destination(destinationAccountId)
                .build();

        assertThrows(NoBalanceEnoughException.class,
                () -> transferEventProcessor.apply(eventRequest));
    }

    @Test
    void testTransferButAccountSelectFails() {
        String originAccountId = "100";
        String destinationAccountId = "200";
        long transferAmount = 15L;

        doThrow(new RuntimeException("Database error"))
                .when(accountRepository)
                .findById(originAccountId);

        EventRequest eventRequest = EventRequest.builder()
                .type(EventRequestType.TRANSFER)
                .amount(transferAmount)
                .origin(originAccountId)
                .destination(destinationAccountId)
                .build();

        assertThrows(RuntimeException.class,
                () -> transferEventProcessor.apply(eventRequest));
    }

    @Test
    void testTransferButSecondEventFailToInsert() {
        String originAccountId = "100";
        String destinationAccountId = "200";
        long originInitialBalance = 50L;
        long destinationInitialBalance = 20L;
        long transferAmount = 15L;

        AccountEntity originAccount = accountRepository.save(
                new AccountEntity(originAccountId, originInitialBalance));
        AccountEntity destinationAccount = accountRepository.save(
                new AccountEntity(destinationAccountId, destinationInitialBalance));

        eventRepository.save(EventEntity.from(
                UUID.randomUUID(),
                EventEntityType.DEPOSIT,
                originAccount,
                originInitialBalance));

        doThrow(new RuntimeException())
                .when(eventRepository)
                .save(argThat(event ->
                        event.getType() == EventEntityType.TRANSFER_OUT));

        EventRequest eventRequest = EventRequest.builder()
                .type(EventRequestType.TRANSFER)
                .amount(transferAmount)
                .origin(originAccountId)
                .destination(destinationAccountId)
                .build();

        assertThrows(RuntimeException.class, () ->
                transferEventProcessor.apply(eventRequest));

        List<EventEntity> events = eventRepository.findAll();
        assertEquals(1, events.size());
        assertEquals(EventEntityType.DEPOSIT, events.getFirst().getType());

        boolean hasTransferIn = events.stream()
                .anyMatch(event ->
                        event.getType() == EventEntityType.TRANSFER_IN);
        assertFalse(hasTransferIn);
    }
}
