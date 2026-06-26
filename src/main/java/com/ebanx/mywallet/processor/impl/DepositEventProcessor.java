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

/**
 * The deposit events processor
 */
@Service
@RequiredArgsConstructor
public class DepositEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    /**
     * Creates new deposit event. Creates account if isn't saved yet.
     * Persist account balance refresh along with event creation.
     * @param eventRequest the event request payload.
     * @return the event result.
     */
    @Override
    @Transactional
    public EventResult apply(final EventRequest eventRequest) {
        Assert.notNull(eventRequest,
                "event request can't be null");
        Assert.hasText(eventRequest.getDestination(),
                "must inform destination account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");

        final AccountEntity accountEntity =
                accountRepository.selectPersistAccount(eventRequest.getDestination());

        final EventEntity eventEntity = EventEntity.from(
                UUID.randomUUID(),
                DEPOSIT,
                accountEntity,
                eventRequest.getAmount());
        accountEntity.refreshBalanceAgainstAmount(eventEntity.getAmount());
        eventRepository.save(eventEntity);
        accountRepository.save(accountEntity);
        return EventResult.fromDepositEvent(
                accountEntity.getId(),
                accountEntity.getBalance());
    }

}
