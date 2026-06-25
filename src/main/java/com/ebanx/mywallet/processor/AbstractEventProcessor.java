package com.ebanx.mywallet.processor;

import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;

import java.util.function.Function;

public interface AbstractEventProcessor extends Function<EventRequest, EventResult> {
}
