package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.repository.EventRepository;
import com.ebanx.mywallet.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final EventRepository eventRepository;

    @Override
    public Long getBalance(String accountId) {
        return Optional.ofNullable(eventRepository.selectSumAmountByAccountId(accountId))
                .orElseThrow(AccountNotFoundException::new);
    }
}
