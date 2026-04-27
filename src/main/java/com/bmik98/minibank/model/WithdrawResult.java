package com.bmik98.minibank.model;

public record WithdrawResult(
        int accountId,
        int withdrawnAmount,
        int accountBalance
) {
}
