package com.ebanx.mywallet.controller;

import com.ebanx.mywallet.model.rest.EventRequest;
import com.ebanx.mywallet.model.rest.EventResult;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface AccountController {
    ResponseEntity<Long> getBalance(@RequestParam("account_id")
                    @NotEmpty(message = "must inform account_id")
                    final String accountId);
    ResponseEntity<EventResult> postEvent(@RequestBody EventRequest eventRequest);
}
