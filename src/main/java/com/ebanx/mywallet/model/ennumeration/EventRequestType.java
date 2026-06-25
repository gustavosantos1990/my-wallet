package com.ebanx.mywallet.model.ennumeration;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventRequestType {

    DEPOSIT("deposit"),
    WITHDRAWAL("withdrawal"),
    TRANSFER("transfer");

    @JsonValue
    private final String type;

    public static EventRequestType fromType(final String type) {
        if (type == null) {
            return null;
        }
        return EventRequestType.valueOf(type.toUpperCase());
    }
}
