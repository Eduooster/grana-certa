package com.granacerta.modules.dashboard.web.dto;


import java.math.BigDecimal;
import java.time.LocalDate;

public record UpcomingCommitmentResponse(
        String name,
        BigDecimal amount,
        LocalDate dueDate
) {
}