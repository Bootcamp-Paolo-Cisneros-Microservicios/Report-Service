package com.bootcamp.report_service.dto.response;

import com.bootcamp.report_service.model.enums.CreditType;

import java.util.List;

public record CardMovementsResponse(
        String cardId,
        CreditType creditType,
        List<TransactionResponse> lastMovements
) {
}
