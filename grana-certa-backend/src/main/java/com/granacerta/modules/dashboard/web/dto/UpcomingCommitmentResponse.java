package com.granacerta.modules.dashboard.web.dto;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpcomingCommitmentResponse(
        String name,
        BigDecimal amount,
        LocalDate dueDate,
        UUID referenceId,
        String type,
        String categoryName
) {
}