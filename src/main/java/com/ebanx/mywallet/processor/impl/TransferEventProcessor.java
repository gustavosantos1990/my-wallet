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

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.ebanx.mywallet.model.ennumeration.EventEntityType.TRANSFER_IN;
import static com.ebanx.mywallet.model.ennumeration.EventEntityType.TRANSFER_OUT;

@Service
@RequiredArgsConstructor
public class TransferEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    private record TransferContext(AccountEntity origin,
                                   Long originBalance,
                                   AccountEntity destination,
                                   Long destinationBalance) { }

    @Override
    @Transactional
    public EventResult apply(EventRequest eventRequest) {
        Assert.notNull(eventRequest,
                "event request can't be null");
        Assert.hasText(eventRequest.getOrigin(),
                "must inform origin account");
        Assert.hasText(eventRequest.getDestination(),
                "must inform destination account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");
        Assert.isTrue(!eventRequest.getOrigin().equals(eventRequest.getDestination()),
                "origin and destination account can't be the same");
        /**
         * Origin Account exists?
         *  Yes, continue
         *  No, then return AccountNotFoundException
         * Destination Account exists?
         *  Yes, continue
         *  No, then return AccountNotFoundException
         * There is enough balance on Origin Account?
         *  Yes, continue
         *  No, then return NoBalanceEnoughException
         * Get correlation_id
         * Save transfer_out event for Origin account
         * Save transfer_in event for Origin account
         * Get updated balance from both accounts
         * Return event result
         */
        final TransferContext transferContext = loadTransferContext(eventRequest);
        final AccountEntity originAccount = transferContext.origin();
        final Long originBalance = transferContext.originBalance();
        final AccountEntity destinationAccount = transferContext.destination();
        final Long destinationBalance = transferContext.destinationBalance();

        if (originBalance.compareTo(eventRequest.getAmount()) < 0) {
            throw new NoBalanceEnoughException();
        }

        final UUID transferCorrelationId = UUID.randomUUID();
        final Long negativeTransferAmount = Math.negateExact(eventRequest.getAmount());
        final EventEntity transferInEventEntity = EventEntity.from(
                transferCorrelationId,
                TRANSFER_IN,
                destinationAccount,
                eventRequest.getAmount());
        final EventEntity transferOutEventEntity = EventEntity.from(
                transferCorrelationId,
                TRANSFER_OUT,
                originAccount,
                negativeTransferAmount);
        eventRepository.saveAll(List.of(transferInEventEntity, transferOutEventEntity));

        final Long updatedOriginBalance = originBalance - eventRequest.getAmount();
        final Long updatedDestinationBalance = destinationBalance + eventRequest.getAmount();

        return EventResult.fromTransferEvent(
                originAccount.getId(),
                updatedOriginBalance,
                destinationAccount.getId(),
                updatedDestinationBalance);
    }

    private TransferContext loadTransferContext(final EventRequest eventRequest) {
        try {
            final CompletableFuture<AccountEntity> asyncSelectOriginAccount =
                    CompletableFuture.supplyAsync(() -> accountRepository.findById(eventRequest.getOrigin())
                            .orElseThrow(AccountNotFoundException::new));
            final CompletableFuture<Long> asyncSelectOriginBalance =
                    CompletableFuture.supplyAsync(() ->
                            eventRepository.selectSumAmountByAccountId(eventRequest.getOrigin()));
            final CompletableFuture<AccountEntity> asyncSelectDestinationAccount =
                    CompletableFuture.supplyAsync(() -> accountRepository.findById(eventRequest.getDestination())
                            .orElseThrow(AccountNotFoundException::new));
            final CompletableFuture<Long> asyncSelectDestinationBalance =
                    CompletableFuture.supplyAsync(() ->
                            eventRepository.selectSumAmountByAccountId(eventRequest.getDestination()));

            CompletableFuture.allOf(
                    asyncSelectOriginAccount,
                    asyncSelectOriginBalance,
                    asyncSelectDestinationAccount,
                    asyncSelectDestinationBalance);

            return new TransferContext(
                    asyncSelectOriginAccount.get(),
                    asyncSelectOriginBalance.get(),
                    asyncSelectDestinationAccount.get(),
                    asyncSelectDestinationBalance.get());
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
