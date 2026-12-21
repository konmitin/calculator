package com.deal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScoringDataDto(
        @NotNull(message="Поле amount не может быть пустым")
        BigDecimal amount,
        @NotNull(message="Поле term не может быть пустым")
        Integer term,
        @NotBlank(message="Поле firstName не может быть пустым")
        String firstName,
        @NotBlank(message="Поле lastName не может быть пустым")
        String lastName,
        @NotBlank(message="Поле middleName не может быть пустым")
        String middleName,
        @NotNull(message="Поле birthDate не может быть пустым")
        LocalDate birthDate,
        @NotBlank(message = "Поле passportSeries не может быть пустым")
        @Pattern(regexp = "\\d{4}", message = "Поле passportSeries должно содержать 4 цифры без пробела")
        String passportSeries,
        @NotBlank(message = "Поле passportNumber не может быть пустым")
        @Pattern(regexp = "\\d{6}", message = "Поле passportNumber должно содержать 6 цифр без пробела")
        String passportNumber,
        @NotNull(message="Поле isInsuranceEnabled не может быть пустым")
        Boolean isInsuranceEnabled,
        @NotNull(message="Поле isSalaryClient не может быть пустым")
        Boolean isSalaryClient
) {}
