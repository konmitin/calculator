package com.deal.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record LoanOfferDto(
        @NotNull(message = "Поле statementId не может быть пустым")
        UUID statementId,
        @NotNull(message = "Поле requestedAmount не может быть пустым")
        BigDecimal requestedAmount,
        @NotNull(message = "Поле totalAmount не может быть пустым")
        BigDecimal totalAmount,
        @NotNull(message = "Поле term не может быть пустым")
        Integer term,
        @NotNull(message = "Поле monthlyPayment не может быть пустым")
        BigDecimal monthlyPayment,
        @NotNull(message = "Поле rate не может быть пустым")
        BigDecimal rate,
        @NotNull(message = "Поле isInsuranceEnabled не может быть пустым")
        Boolean isInsuranceEnabled,
        @NotNull(message = "Поле isSalaryClient не может быть пустым")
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
