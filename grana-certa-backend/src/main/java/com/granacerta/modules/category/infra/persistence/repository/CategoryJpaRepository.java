package com.granacerta.modules.category.infra.persistence.repository;

import com.granacerta.modules.category.domain.entity.Category;
import com.granacerta.modules.category.domain.enums.CategorySource;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.infra.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.nio.channels.FileChannel;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, UUID> {

    Optional<CategoryEntity> findByIdAndUserIdAndStatus(
            UUID categoryId,
            UUID userId,
            CategoryStatus status
    );

    Optional<CategoryEntity> findByCodeAndCategorySource(String name, CategorySource categorySource);

    @Query("""
    SELECT c
    FROM CategoryEntity c
    WHERE c.status = :status
      AND (
          c.userId = :userId
          OR (c.categorySource = :source AND c.userId IS NULL)
      )
    ORDER BY c.name ASC
""")
    List<CategoryEntity> findAllAvailableForUser(
            @Param("userId") UUID userId,
            @Param("source") CategorySource source,
            @Param("status") CategoryStatus status
    );

    @Query("""
    SELECT c
    FROM CategoryEntity c
    WHERE c.id = :categoryId
      AND c.status = :status
      AND (
          c.userId = :userId
          OR (c.categorySource = :source AND c.userId IS NULL)
      )
""")
    Optional<CategoryEntity> findAvailableCategoryById(
            @Param("categoryId") UUID categoryId,
            @Param("userId") UUID userId,
            @Param("source") CategorySource source,
            @Param("status") CategoryStatus status
    );
}
