package com.granacerta.modules.category.application.command;

import java.util.UUID;
public record ListCategoriesCommand(
        UUID userId
) {
}
