package com.deal.dto;

import com.deal.validation.Adult;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanStatementRequestDto(
        @NotNull(message="Поле amount не может быть пустым")
        @DecimalMin(value = "100000", message = "Minimum loan amount 100000")
        BigDecimal amount,
        @NotNull(message="Поле term не может быть пустым")
        @Min(value = 24, message = "Minimum loan term 24 (months)")
        Integer term,
        @NotBlank(message="Поле firstName не может быть пустым")
        String firstName,
        @NotBlank(message="Поле lastName не может быть пустым")
        String lastName,
        @NotBlank(message="Поле middleName не может быть пустым")
        String middleName,
        @NotBlank(message="Поле email не может быть пустым")
        @Email(message="Некорректный формат email")
        String email,
        @NotNull(message="Поле birthDate не может быть пустым")
        @Adult(message = "Возраст заемщика должен быть не менее 21 года")
        LocalDate birthDate,
        @NotBlank(message = "Поле passportSeries не может быть пустым")
        @Pattern(regexp = "\\d{4}", message = "Поле passportSeries должно содержать 4 цифры без пробела")
        String passportSeries,
        @NotBlank(message = "Поле passportNumber не может быть пустым")
        @Pattern(regexp = "\\d{6}", message = "Поле passportNumber должно содержать 6 цифр без пробела")
        String passportNumber
) {
    @Override
    public String toString() {
        return "LoanStatementRequestDto[" +
                "amount=" + amount +
                ", term=" + term +
                ", firstName=" + firstName +
                ", email=" + maskEmail(email) +
                ", birthdate=***" +
                ", passportSeries=****" +
                ", passportNumber=******" +
                "]";
    }

    private static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        return email.charAt(0) + "***" + email.substring(email.indexOf("@"));
    }
}
