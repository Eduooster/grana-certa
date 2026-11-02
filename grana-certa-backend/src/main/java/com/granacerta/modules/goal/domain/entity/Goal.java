package com.granacerta.modules.goal.domain.entity;

import com.granacerta.modules.goal.domain.enums.GoalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Goal {
    private UUID id;
    private UUID userId;
    private UUID categoryId;
    private BigDecimal limitAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private GoalStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Goal() {
    }

    private Goal(
            UUID userId,
            UUID categoryId,
            BigDecimal limitAmount,
            LocalDate startDate,
            LocalDate endDate,
            GoalStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {

        this.userId = userId;
        this.categoryId = categoryId;
        this.limitAmount = limitAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public static Goal create(
            UUID userId,
            UUID categoryId,
            BigDecimal limitAmount,
            LocalDate startDate,
            LocalDate endDate
    ) {
        Objects.requireNonNull(userId, "User ID is required");
        Objects.requireNonNull(categoryId, "Category ID is required");
        Objects.requireNonNull(limitAmount, "Limit amount is required");
        Objects.requireNonNull(startDate, "Start date is required");
        Objects.requireNonNull(endDate, "End date is required");

        if (limitAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Limit amount must be greater than zero"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        return new Goal(
                userId,
                categoryId,
                limitAmount,
                startDate,
                endDate,
                GoalStatus.ACTIVE,
                now,
                now
        );
    }
    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setStatus(GoalStatus status) {
        this.status = status;
    }



    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Goal goal = (Goal) o;
        return Objects.equals(id, goal.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
