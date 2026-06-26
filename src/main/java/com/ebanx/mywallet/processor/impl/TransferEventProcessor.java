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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.ebanx.mywallet.model.ennumeration.EventEntityType.TRANSFER_IN;
import static com.ebanx.mywallet.model.ennumeration.EventEntityType.TRANSFER_OUT;

/**
 * The transfer events processor
 */
@Service
@RequiredArgsConstructor
public class TransferEventProcessor implements AbstractEventProcessor {

    private final AccountRepository accountRepository;

    private final EventRepository eventRepository;

    private record TransferContext(AccountEntity origin,
                                   AccountEntity destination) { }

    /**
     * Creates new transfer event. Creates destination account if
     * isn't saved yet, however origin account must be previously
     * created.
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
        Assert.hasText(eventRequest.getDestination(),
                "must inform destination account");
        Assert.notNull(eventRequest.getAmount(),
                "amount can't be null");
        Assert.isTrue(!eventRequest.getOrigin().equals(eventRequest.getDestination()),
                "origin and destination account can't be the same");

        final TransferContext transferContext = loadTransferContext(eventRequest);
        final AccountEntity originAccount = transferContext.origin();
        final AccountEntity destinationAccount = transferContext.destination();

        if (originAccount.getBalance().compareTo(eventRequest.getAmount()) < 0) {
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
        destinationAccount.refreshBalanceAgainstAmount(eventRequest.getAmount());
        originAccount.refreshBalanceAgainstAmount(negativeTransferAmount);

        eventRepository.save(transferInEventEntity);
        eventRepository.save(transferOutEventEntity);
        accountRepository.save(destinationAccount);
        accountRepository.save(originAccount);

        return EventResult.fromTransferEvent(
                originAccount.getId(),
                originAccount.getBalance(),
                destinationAccount.getId(),
                destinationAccount.getBalance());
    }

    private TransferContext loadTransferContext(final EventRequest eventRequest) {
        try {
            final CompletableFuture<AccountEntity> asyncSelectOriginAccount =
                    CompletableFuture.supplyAsync(() -> accountRepository.findById(eventRequest.getOrigin())
                            .orElseThrow(AccountNotFoundException::new));
            final CompletableFuture<AccountEntity> asyncSelectDestinationAccount =
                    CompletableFuture.supplyAsync(() ->
                            accountRepository.selectPersistAccount(eventRequest.getDestination()));

            CompletableFuture.allOf(
                    asyncSelectOriginAccount,
                    asyncSelectDestinationAccount);

            return new TransferContext(
                    asyncSelectOriginAccount.get(),
                    asyncSelectDestinationAccount.get());
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
