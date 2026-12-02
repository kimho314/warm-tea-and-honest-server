package com.luna.warmteaandhonestreviews.domain;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(value = "CATEGORIES")
public record CategoryEntity(
    @Id @Column(value = "CATEGORY_ID") Long id,
    @Column(value = "NAME") String name,
    @CreatedDate @Column(value = "CREATED_AT") LocalDateTime createdAt,
    @LastModifiedDate @Column(value = "UPDATED_AT") LocalDateTime updatedAt
) {

    public CategoryEntity(String name) {
        this(0L, name, LocalDateTime.now(), LocalDateTime.now());
    }
}
