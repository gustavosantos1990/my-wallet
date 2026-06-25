package com.ebanx.mywallet.processor.impl;

import com.ebanx.mywallet.model.entity.AccountEntity;
import com.ebanx.mywallet.model.entity.EventEntity;
import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import com.ebanx.mywallet.processor.AbstractEventProcessor;
import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.UUID;

import static com.ebanx.mywallet.model.ennumeration.EventEntityType.DEPOSIT;

@Service
@RequiredArgsConstructor
public class DepositEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    private record AccountBalancePair(AccountEntity accountEntity, Long currentBalance) { }

    @Override
    @Transactional
    public EventResult apply(final EventRequest eventRequest) {
        Assert.notNull(eventRequest,
                "event request can't be null");
        Assert.hasText(eventRequest.getDestination(),
                "must inform destination account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");
        /**
         * Account exists?
         *  Yes, continue
         *  No, then save account
         * Save deposit event
         * Get updated balance
         * Return event result
         */
        final AccountBalancePair accountBalancePair = selectPersistAccount(eventRequest.getDestination());
        final AccountEntity savedAccountEntity = accountBalancePair.accountEntity();
        final Long currentBalance = accountBalancePair.currentBalance();

        final EventEntity eventEntity = EventEntity.from(
                UUID.randomUUID(),
                DEPOSIT,
                savedAccountEntity,
                eventRequest.getAmount());
        eventRepository.save(eventEntity);
        final Long updatedBalance = currentBalance + eventEntity.getAmount();
        return EventResult.fromDepositEvent(savedAccountEntity.getId(), updatedBalance);
    }

    private AccountBalancePair selectPersistAccount(final String accountId) {
        return accountRepository.findById(accountId)
                .map(entity -> new AccountBalancePair(entity, eventRepository.selectSumAmountByAccountId(accountId)))
                .orElseGet(() -> createAccount(accountId));
    }

    private AccountBalancePair createAccount(final String accountId) {
        final AccountEntity newAccount = accountRepository.save(new AccountEntity(accountId));
        final Long initialBalance = 0L;
        return new AccountBalancePair(newAccount, initialBalance);
    }

}
