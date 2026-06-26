package com.ebanx.mywallet.processor;

import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;

import java.util.function.Function;

/**
 * Abstract event interface
 */
public interface AbstractEventProcessor extends Function<EventRequest, EventResult> {
}
