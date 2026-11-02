package com.granacerta.modules.category.application.usecase;

import com.granacerta.modules.category.domain.repository.CategoryRepository;

public class DeleteCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public DeleteCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }


    public void execute() {

    }
}
