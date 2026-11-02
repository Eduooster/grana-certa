package com.granacerta.unit.web;

import com.granacerta.modules.goal.application.usecase.GoalProgressResult;
import com.granacerta.modules.goal.web.mapper.GoalWebMapperImpl;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GoalProgressResponseTest {

    @Test
    void mappedProgressSerializesAllResultFields() {
        UUID goalId = UUID.randomUUID();
        GoalProgressResult result = new GoalProgressResult(
                goalId, new BigDecimal("1000.00"), new BigDecimal("250.00"),
                new BigDecimal("750.00"), new BigDecimal("25.00"));

        var response = new GoalWebMapperImpl().toProgressResponse(result);
        var jackson = JsonMapper.builder().build();
        var json = jackson.readTree(jackson.writeValueAsString(response));

        assertEquals(5, json.size());
        assertEquals(goalId.toString(), json.get("goalId").asText());
        assertEquals(0, result.limitAmount().compareTo(json.get("limitAmount").decimalValue()));
        assertEquals(0, result.spentAmount().compareTo(json.get("spentAmount").decimalValue()));
        assertEquals(0, result.remainingAmount().compareTo(json.get("remainingAmount").decimalValue()));
        assertEquals(0, result.percentageUsed().compareTo(json.get("percentageUsed").decimalValue()));
    }
}
