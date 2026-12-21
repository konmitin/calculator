package com.deal.dto;

import java.math.BigDecimal;

public record CreditDto(
        BigDecimal amount,
        Integer term,
        BigDecimal monthlyPayment,
        BigDecimal rate,
        BigDecimal psk,
        Boolean isInsuranceEnabled,
        Boolean isSalaryClient,
        PaymentScheduleDto paymentSchedule
) {}
