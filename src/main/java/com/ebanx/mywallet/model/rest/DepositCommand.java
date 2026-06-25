package com.ebanx.mywallet.model.rest;

public record DepositCommand(String deposit, String destination, long amount) {
}
