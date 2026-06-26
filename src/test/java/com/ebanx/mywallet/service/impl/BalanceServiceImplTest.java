package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BalanceServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private BalanceServiceImpl balanceService;

    @Test
    void testGetBalanceHappyPath() {
        final String accountId = "100";
        final Long expectedBalance = 50L;

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(new AccountEntity(accountId, expectedBalance)));

        Long balance = balanceService.getBalance(accountId);

        assertNotNull(balance);
        assertEquals(expectedBalance, balance);

        verify(accountRepository).findById(accountId);
    }

    @Test
    void testGetBalanceAccountNotFound() {
        final String accountId = "999";

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.empty());


        assertThrows(AccountNotFoundException.class,
                () -> balanceService.getBalance(accountId));

        verify(accountRepository).findById(accountId);
    }
}
