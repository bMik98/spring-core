package com.bmik98.minibank.model;

public record CloseAccountResult(
        int closedAccountId,
        int transferredAmount,
        int depositAccountId
) {
}
