package com.luna.warmteaandhonestreviews.dto;

import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import java.time.LocalDateTime;

public record CategoryDto(String id, String name, LocalDateTime createdAt) {

    public static CategoryDto of(CategoryEntity categoryEntity) {
        return new CategoryDto(
            categoryEntity.id().toString(),
            categoryEntity.name(),
            categoryEntity.createdAt()
        );
    }
}
