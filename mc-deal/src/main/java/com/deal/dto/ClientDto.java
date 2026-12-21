package com.deal.dto;

import com.deal.validation.Adult;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ClientDto(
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
        LocalDate birthDate
) {}
