package com.ebanx.mywallet.controller.impl;

import com.ebanx.mywallet.controller.AccountController;
import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import com.ebanx.mywallet.service.AccountService;
import com.ebanx.mywallet.service.BalanceService;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;

    private final BalanceService balanceService;

    @Override
    @GetMapping("/balance")
    public ResponseEntity<Long> getBalance(
            @RequestParam("account_id")
            @NotEmpty(message = "must inform account_id")
            final String accountId) {
        return ResponseEntity.ok(balanceService.getBalance(accountId));
    }

    @Override
    @PostMapping("/event")
    public ResponseEntity<EventResult> postEvent(
            @RequestBody @Validated EventRequest eventRequest) {
        EventResult eventResult = accountService.process(eventRequest);
        return ResponseEntity.status(CREATED).body(eventResult);
    }


}
