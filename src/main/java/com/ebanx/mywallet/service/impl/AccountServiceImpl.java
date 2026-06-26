package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import com.ebanx.mywallet.processor.AbstractEventProcessor;
import com.ebanx.mywallet.processor.impl.DepositEventProcessor;
import com.ebanx.mywallet.processor.impl.TransferEventProcessor;
import com.ebanx.mywallet.processor.impl.WithdrawEventProcessor;
import com.ebanx.mywallet.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final DepositEventProcessor depositEventProcessor;
    private final WithdrawEventProcessor withdrawEventProcessor;
    private final TransferEventProcessor transferEventProcessor;

    /**
     * use to route event request to right event processor
     * @param eventRequest
     * @return
     */
    @Override
    public EventResult process(final EventRequest eventRequest) {
        final AbstractEventProcessor abstractEventProcessor =
                switch (eventRequest.getType()) {
            case DEPOSIT -> depositEventProcessor;
            case WITHDRAW -> withdrawEventProcessor;
            case TRANSFER -> transferEventProcessor;
        };

        return abstractEventProcessor.apply(eventRequest);
    }

}
