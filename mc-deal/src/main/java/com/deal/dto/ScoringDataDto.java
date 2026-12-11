package com.deal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record ScoringDataDto(
        @NotBlank(message="Поле amount не может быть пустым")
        Double amount,
        @NotBlank(message="Поле term не может быть пустым")
        Integer term,
        @NotBlank(message="Поле firstName не может быть пустым")
        String firstName,
        @NotBlank(message="Поле lastName не может быть пустым")
        String lastName,
        @NotBlank(message="Поле middleName не может быть пустым")
        String middleName,
        @NotBlank(message="Поле birthDate не может быть пустым")
        LocalDate birthDate,
        @NotNull(message = "Поле passportSeries не может быть пустым")
        @Pattern(regexp = "\\d{4}", message = "Поле passportSeries должно содержать 4 цифры без пробела")
        String passportSeries,
        @NotNull(message = "Поле passportNumber не может быть пустым")
        @Pattern(regexp = "\\d{6}", message = "Поле passportNumber должно содержать 6 цифр без пробела")
        String passportNumber,
        @NotBlank(message="Поле isInsuranceEnabled не может быть пустым")
        Boolean isInsuranceEnabled,
        @NotBlank(message="Поле isSalaryClient не может быть пустым")
        Boolean isSalaryClient
) {}
