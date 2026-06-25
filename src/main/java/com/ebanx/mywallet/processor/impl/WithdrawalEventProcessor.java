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

import static com.ebanx.mywallet.model.ennumeration.EventEntityType.WITHDRAWAL;

@Service
@RequiredArgsConstructor
public class WithdrawalEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    @Override
    @Transactional
    public EventResult apply(EventRequest eventRequest) {
        Assert.notNull(eventRequest,
                "event request can't be null");
        Assert.hasText(eventRequest.getOrigin(),
                "must inform origin account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");
        /**
         * Account exists?
         *  Yes, continue
         *  No, then return AccountNotFoundException
         * There is enough balance?
         *  Yes, continue
         *  No, then return NoBalanceEnoughException
         * Save withdrawal event
         *  Transform amount into negative value
         * Get updated balance
         * Return event result
         */
        final AccountEntity originAccount =
                accountRepository.findById(eventRequest.getOrigin())
                        .orElseThrow(AccountNotFoundException::new);

        final Long originBalance =
                eventRepository.selectSumAmountByAccountId(eventRequest.getOrigin());

        if (originBalance.compareTo(eventRequest.getAmount()) < 0) {
            throw new NoBalanceEnoughException();
        }

        final Long negativeTransferAmount = Math.negateExact(eventRequest.getAmount());
        final EventEntity eventEntity = EventEntity.from(
                UUID.randomUUID(),
                WITHDRAWAL,
                originAccount,
                negativeTransferAmount);
        eventRepository.save(eventEntity);

        final Long updatedAmount = originBalance - eventRequest.getAmount();

        return EventResult.fromDepositEvent(eventRequest.getOrigin(), updatedAmount);
    }

}
