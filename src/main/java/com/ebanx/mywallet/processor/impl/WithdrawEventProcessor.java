package com.ebanx.mywallet.processor.impl;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.exception.NoBalanceEnoughException;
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

import static com.ebanx.mywallet.model.ennumeration.EventEntityType.WITHDRAW;

/**
 * The withdrawal event processor
 */
@Service
@RequiredArgsConstructor
public class WithdrawEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    /**
     * Creates new withdrawal event. Fails if origin account is
     * not created yet.
     * Persist account balance refresh along with event creation.
     * @param eventRequest the event request payload.
     * @return the event result.
     */
    @Override
    @Transactional
    public EventResult apply(EventRequest eventRequest) {
        Assert.notNull(eventRequest,
                "event request can't be null");
        Assert.hasText(eventRequest.getOrigin(),
                "must inform origin account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");

        final AccountEntity originAccount =
                accountRepository.findById(eventRequest.getOrigin())
                        .orElseThrow(AccountNotFoundException::new);

        if (originAccount.getBalance().compareTo(eventRequest.getAmount()) < 0) {
            throw new NoBalanceEnoughException();
        }

        final Long negativeTransferAmount = Math.negateExact(eventRequest.getAmount());
        final EventEntity eventEntity = EventEntity.from(
                UUID.randomUUID(),
                WITHDRAW,
                originAccount,
                negativeTransferAmount);
        originAccount.refreshBalanceAgainstAmount(negativeTransferAmount);
        eventRepository.save(eventEntity);
        accountRepository.save(originAccount);

        return EventResult.fromWithdrawEvent(
                eventRequest.getOrigin(),
                originAccount.getBalance());
    }

}
