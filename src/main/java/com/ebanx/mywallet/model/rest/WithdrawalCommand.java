package com.ebanx.mywallet.model.rest;

public record WithdrawalCommand(String deposit, String destination, long amount) {
}