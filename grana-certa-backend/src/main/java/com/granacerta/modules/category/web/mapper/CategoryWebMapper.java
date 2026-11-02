package com.granacerta.modules.category.web.mapper;

import com.granacerta.modules.category.application.command.CreateCategoryCommand;
import com.granacerta.modules.category.application.result.CreateCategoryResult;
import com.granacerta.modules.category.application.usecase.CategoryResult;
import com.granacerta.modules.category.web.dto.CategoryResponse;
import com.granacerta.modules.category.web.dto.CreateCategoryRequest;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CategoryWebMapper {
     CreateCategoryCommand toCreateCommand(CreateCategoryRequest request, UUID userId);

    CategoryResponse toResponse(CreateCategoryResult result);

    List<CategoryResponse > toResponse (List<CategoryResult> results);
}
