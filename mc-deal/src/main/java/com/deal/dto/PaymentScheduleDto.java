package com.deal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentScheduleDto {
    Integer number;
    LocalDate date;
    BigDecimal totalPayment;
    BigDecimal interestPayment;
    BigDecimal debtPayment;
    BigDecimal remainingDebt;
}
