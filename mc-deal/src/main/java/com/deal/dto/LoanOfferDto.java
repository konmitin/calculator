package com.deal.dto;

import java.util.UUID;

public record LoanOfferDto(
        UUID statementId,
        Double requestedAmount,
        Double totalAmount,
        Integer term,
        Double monthlyPayment,
        Float rate,
        Boolean isInsuranceEnabled,
        Boolean isSalaryClient
) {
    public LoanOfferDto withStatementId(UUID statementId) {
        return new LoanOfferDto(
                statementId,
                this.requestedAmount,
                this.totalAmount,
                this.term,
                this.monthlyPayment,
                this.rate,
                this.isInsuranceEnabled,
                this.isSalaryClient
        );
    }
}
