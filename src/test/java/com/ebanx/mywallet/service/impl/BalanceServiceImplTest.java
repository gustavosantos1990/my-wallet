package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BalanceServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private BalanceServiceImpl balanceService;

    @Test
    void testGetBalanceHappyPath() {
        final String accountId = "100";
        final Long expectedBalance = 50L;

        when(eventRepository.selectSumAmountByAccountId(accountId))
                .thenReturn(expectedBalance);

        Long balance = balanceService.getBalance(accountId);

        assertNotNull(balance);
        assertEquals(expectedBalance, balance);

        verify(eventRepository).selectSumAmountByAccountId(accountId);
    }

    @Test
    void testGetBalanceAccountNotFound() {
        final String accountId = "999";

        when(eventRepository.selectSumAmountByAccountId(accountId))
                .thenReturn(null);

        assertThrows(AccountNotFoundException.class,
                () -> balanceService.getBalance(accountId));

        verify(eventRepository).selectSumAmountByAccountId(accountId);
    }
}
