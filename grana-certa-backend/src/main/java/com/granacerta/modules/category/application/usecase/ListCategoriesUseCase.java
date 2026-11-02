package com.granacerta.modules.category.application.usecase;

import com.granacerta.modules.category.domain.repository.CategoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class ListCategoriesUseCase {

    private final CategoryRepository categoryRepository;

    public ListCategoriesUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResult> execute(UUID userId) {

        return categoryRepository.findAllAvailableForUser(userId)
                .stream()
                .map(category -> new CategoryResult(
                        category.getId(),
                        category.getUserId(),
                        category.getParentCategoryId(),
                        category.getName(),
                        category.getType(),
                        category.getStatus(),
                        category.getCategorySource(),
                        category.getCode()
                ))
                .toList();
    }
}
