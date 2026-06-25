package com.ebanx.mywallet.model.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter(AccessLevel.PRIVATE)
public class EventResult {

    /**
     * The origin account
     */
    private EventAccount origin;

    /**
     * The destination account
     */
    private EventAccount destination;

    private EventResult() {

    }

    public static EventResult fromDepositEvent(final String destination,
                                                final Long balance) {
        final EventResult eventResult = new EventResult();
        eventResult.setDestination(new EventAccount(destination, balance));
        return eventResult;
    }

    public static EventResult fromWithdrawalEvent(final String origin,
                                                   final Long balance) {
        final EventResult eventResult = new EventResult();
        eventResult.setOrigin(new EventAccount(origin, balance));
        return eventResult;
    }

    public static EventResult fromTransferEvent(final String origin,
                                                final Long originBalance,
                                                final String destination,
                                                final Long destinationBalance) {
        final EventResult eventResult = new EventResult();
        eventResult.setOrigin(new EventAccount(origin, originBalance));
        eventResult.setDestination(new EventAccount(destination, destinationBalance));
        return eventResult;
    }

    public record EventAccount(String id, Long balance) {
    }
}
