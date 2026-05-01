package com.bmik98.minibank.model;

public record DepositResult(
        int accountId,
        int depositedAmount,
        int accountBalance
) {
}
