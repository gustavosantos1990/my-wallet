package com.ebanx.mywallet.controller.impl;

import com.ebanx.mywallet.controller.ResetController;
import com.ebanx.mywallet.service.ResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reset")
@RequiredArgsConstructor
public class ResetControllerImpl implements ResetController {

    /**
     * The service to clear database records
     */
    private final ResetService resetService;

    /**
     * Endpoint to clear database records
     * @return String OK
     */
    @PostMapping
    public ResponseEntity<String> reset() {
        resetService.reset();
        return ResponseEntity.ok("OK");
    }
}
