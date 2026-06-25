package com.ebanx.mywallet.processor.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.exception.NoBalanceEnoughException;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawalEventProcessorTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private WithdrawalEventProcessor withdrawalEventProcessor;

    @Test
    void testWithdrawalHappyPath() {
        final String originAccountId = "100";
        final Long currentOriginBalance = 50L;
        final Long withdrawalAmount = 10L;
        final Long expectedBalance = 40L;

        final EventRequest eventRequest = EventRequest
                .builder()
                .type(EventRequestType.WITHDRAWAL)
                .amount(withdrawalAmount)
                .origin(originAccountId)
                .build();

        AccountEntity accountEntity = new AccountEntity(originAccountId);
        when(accountRepository.findById(originAccountId))
                .thenReturn(Optional.of(accountEntity));
        when(eventRepository.selectSumAmountByAccountId(originAccountId))
                .thenReturn(currentOriginBalance);

        EventResult result = withdrawalEventProcessor.apply(eventRequest);

        assertNotNull(result);
        assertNotNull(result.getOrigin());
        assertNull(result.getDestination());
        assertEquals(originAccountId, result.getOrigin().id());
        assertEquals(expectedBalance, result.getOrigin().balance());

        verify(accountRepository).findById(originAccountId);
        verify(eventRepository).selectSumAmountByAccountId(originAccountId);
        verify(eventRepository).save(any(EventEntity.class));
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }

    @Test
    void testWithdrawalButAccountIsInvalid() {
        final String originAccountId = "999";
        final Long currentBalance = 0L;
        final Long withdrawalAmount = 10L;

        final EventRequest eventRequest = EventRequest
                .builder()
                .type(EventRequestType.WITHDRAWAL)
                .amount(withdrawalAmount)
                .origin(originAccountId)
                .build();

        when(accountRepository.findById(originAccountId))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> withdrawalEventProcessor.apply(eventRequest));

        verify(accountRepository).findById(originAccountId);
        verify(eventRepository, never())
                .selectSumAmountByAccountId(originAccountId);
        verify(eventRepository, never()).save(any(EventEntity.class));
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }

    @Test
    void testWithdrawalButNoBalanceEnough() {
        final String originAccountId = "100";
        final Long currentBalance = 0L;
        final Long withdrawalAmount = 10L;

        final EventRequest eventRequest = EventRequest
                .builder()
                .type(EventRequestType.WITHDRAWAL)
                .amount(withdrawalAmount)
                .origin(originAccountId)
                .build();

        AccountEntity accountEntity = new AccountEntity(originAccountId);
        when(accountRepository.findById(originAccountId))
                .thenReturn(Optional.of(accountEntity));
        when(eventRepository.selectSumAmountByAccountId(originAccountId))
                .thenReturn(currentBalance);

        assertThrows(NoBalanceEnoughException.class,
                () -> withdrawalEventProcessor.apply(eventRequest));

        verify(accountRepository).findById(originAccountId);
        verify(eventRepository).selectSumAmountByAccountId(originAccountId);
        verify(eventRepository, never()).save(any(EventEntity.class));
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }
}
