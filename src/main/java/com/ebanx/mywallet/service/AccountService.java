package com.ebanx.mywallet.service;

import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;

public interface AccountService {
    EventResult process(EventRequest eventRequest);
}
