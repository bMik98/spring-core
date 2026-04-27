package com.bmik98.minibank.model;

public record TransferResult(
        int sourceAccountId,
        int targetAccountId,
        int withdrawnAmount,
        int commissionAmount,
        int depositedAmount,
        int sourceAccountBalance,
        int targetAccountBalance
) {
}
