package com.granacerta.modules.category.application.usecase;

import com.granacerta.modules.category.domain.enums.CategorySource;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.enums.CategoryType;

import java.util.UUID;

public record CategoryResult(
        UUID id,
        UUID userId,
        UUID parentId,
        String name,
        CategoryType type,
        CategoryStatus status,
        CategorySource source,
        String code
) {
}
