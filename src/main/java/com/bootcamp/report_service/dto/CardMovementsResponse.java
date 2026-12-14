package com.bootcamp.report_service.dto;

import com.bootcamp.report_service.model.CreditType;

import java.util.List;

public record CardMovementsResponse(
        String cardId,
        CreditType creditType,
        List<TransactionResponse> lastMovements
) {
}
