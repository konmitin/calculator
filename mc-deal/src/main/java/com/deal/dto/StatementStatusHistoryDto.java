package com.deal.dto;

import com.deal.enums.StatementStatus;
import com.deal.enums.ChangeType;

import java.time.LocalDateTime;

public record StatementStatusHistoryDto(
        StatementStatus status,
        LocalDateTime time,
        ChangeType changeType
) {}
