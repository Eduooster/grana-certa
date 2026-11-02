package com.granacerta.modules.category.application.command;

import java.util.UUID;
public record UpdateCategoryCommand(
        UUID categoryId,
        String name,
        String description
) {
}
