package com.ebanx.mywallet.processor.impl;

import com.ebanx.mywallet.model.ennumeration.EventRequestType;
import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.model.entity.EventEntity;
import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepositEventProcessorTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private DepositEventProcessor depositEventProcessor;

    @Test
    void testDepositHappyPathForNewAccount() {
        final String destinationAccountId = "100";
        final Long initialBalance = 10L;

        final EventRequest eventRequest = EventRequest
                .builder()
                .type(EventRequestType.DEPOSIT)
                .amount(initialBalance)
                .destination(destinationAccountId)
                .build();

        AccountEntity accountEntity = new AccountEntity(destinationAccountId);
        when(accountRepository.findById(destinationAccountId))
                .thenReturn(Optional.empty());
        when(accountRepository.save(any(AccountEntity.class)))
                .thenReturn(accountEntity);

        EventResult result = depositEventProcessor.apply(eventRequest);

        assertNotNull(result);
        assertNotNull(result.getDestination());
        assertNull(result.getOrigin());
        assertEquals(destinationAccountId, result.getDestination().id());
        assertEquals(initialBalance, result.getDestination().balance());

        verify(accountRepository).findById(destinationAccountId);
        verify(accountRepository).save(any(AccountEntity.class));
        verify(eventRepository).save(any(EventEntity.class));
        verify(eventRepository, never()).selectSumAmountByAccountId(destinationAccountId);
    }

    @Test
    void testDepositHappyPathForExistingAccount() {
        final String destinationAccountId = "100";
        final Long initialBalance = 10L;
        final Long depositAmount = 10L;
        final Long expectedBalance = 20L;

        final EventRequest eventRequest = EventRequest
                .builder()
                .type(EventRequestType.DEPOSIT)
                .amount(depositAmount)
                .destination(destinationAccountId)
                .build();

        AccountEntity accountEntity = new AccountEntity(destinationAccountId);
        when(accountRepository.findById(destinationAccountId))
                .thenReturn(Optional.of(accountEntity));
        when(eventRepository.selectSumAmountByAccountId(destinationAccountId))
                .thenReturn(initialBalance);

        EventResult result = depositEventProcessor.apply(eventRequest);

        assertNotNull(result);
        assertNotNull(result.getDestination());
        assertNull(result.getOrigin());
        assertEquals(destinationAccountId, result.getDestination().id());
        assertEquals(expectedBalance, result.getDestination().balance());

        verify(accountRepository).findById(destinationAccountId);
        verify(eventRepository).save(any(EventEntity.class));
        verify(eventRepository).selectSumAmountByAccountId(destinationAccountId);
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }
}
