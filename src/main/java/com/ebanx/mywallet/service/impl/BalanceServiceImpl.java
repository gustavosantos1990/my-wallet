package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final AccountRepository accountRepository;

    @Override
    public Long getBalance(String accountId) {
        return accountRepository.findById(accountId)
                .map(AccountEntity::getBalance)
                .orElseThrow(AccountNotFoundException::new);
    }
}
