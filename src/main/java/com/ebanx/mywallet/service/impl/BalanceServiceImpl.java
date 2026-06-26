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

    /**
     * Select balance from database, throws {@link AccountNotFoundException}
     * if account doesn't exist.
     * @param accountId the account id
     * @return the balance
     */
    @Override
    public Long getBalance(String accountId) {
        return accountRepository.findById(accountId)
                .map(AccountEntity::getBalance)
                .orElseThrow(AccountNotFoundException::new);
    }
}
