package com.ebanx.mywallet.model.rest;

import com.ebanx.mywallet.model.ennumeration.EventRequestType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

import static com.ebanx.mywallet.model.ennumeration.EventRequestType.DEPOSIT;
import static com.ebanx.mywallet.model.ennumeration.EventRequestType.TRANSFER;
import static com.ebanx.mywallet.model.ennumeration.EventRequestType.WITHDRAWAL;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class EventRequest {

    @NotNull(message = "must inform type")
    private EventRequestType type;

    @Pattern(regexp = "^[0-9]+$", message = "origin account id must be numeric")
    private String origin;

    @NotNull(message = "must inform amount")
    @Positive(message = "amount must be positive")
    private Long amount;

    @Pattern(regexp = "^[0-9]+$", message = "destination account id must be numeric")
    private String destination;

    @AssertTrue(message = "must inform destination for deposit events")
    public boolean isDepositPayloadValid() {
        return !DEPOSIT.equals(type) || StringUtils.hasText(destination);
    }

    @AssertTrue(message = "must inform origin for withdrawal events")
    public boolean isWithdrawalPayloadValid() {
        return !WITHDRAWAL.equals(type) || StringUtils.hasText(origin);
    }

    @AssertTrue(message = "must inform origin for withdrawal events")
    public boolean isTransferPayloadValid() {
        return !TRANSFER.equals(type) || (StringUtils.hasText(origin) && StringUtils.hasText(destination));
    }

}
