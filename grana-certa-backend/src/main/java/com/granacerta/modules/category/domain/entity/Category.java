package com.granacerta.modules.category.domain.entity;

import com.granacerta.modules.category.application.command.CreateCategoryCommand;
import com.granacerta.modules.category.domain.enums.CategorySource;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.enums.CategoryType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Category {
        private UUID id;
        private UUID userId;
        private UUID parentCategoryId;
        private String name;
        private CategoryType type;
        private CategoryStatus status;
          private CategorySource categorySource;
          private String externalId;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    private String code;


    public static Category create(CreateCategoryCommand command) {

        Category category = new Category();
        category.userId = command.userId();
        if (command.parentCategoryId() != null) {
            category.parentCategoryId = command.parentCategoryId();
        }
        category.name = command.name();
        category.type = command.type();
        category.categorySource = CategorySource.MANUAL;
        category.status = CategoryStatus.ACTIVE;

        return category;


    }

    public static Category createSystemCategory(String name, String code, CategoryType type) {
        Category category = new Category();

        category.code = code;
        category.name = name;
        category.type = type;
        category.status = CategoryStatus.ACTIVE;
        category.categorySource = CategorySource.SYSTEM;
        return category;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public CategorySource getCategorySource() {
        return categorySource;
    }

    public void setCategorySource(CategorySource categorySource) {
        this.categorySource = categorySource;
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

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getParentCategoryId() {
        return parentCategoryId;
    }

    public void setParentCategoryId(UUID parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }

    public CategoryStatus getStatus() {
        return status;
    }

    public void setStatus(CategoryStatus status) {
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
        Category category = (Category) o;
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}