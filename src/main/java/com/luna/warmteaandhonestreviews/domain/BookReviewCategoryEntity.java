package com.luna.warmteaandhonestreviews.domain;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(value = "BOOK_REVIEW_CATEGORY")
public record BookReviewCategoryEntity(
    @Id @Column(value = "BOOK_REVIEW_CATEGORY_ID") Long bookReviewCategoryId,
    @Column(value = "CATEGORY_ID") Long categoryId,
    @Column(value = "BOOK_REVIEW_ID") Long bookReviewId,
    @CreatedDate @Column(value = "CREATED_AT") LocalDateTime createdAt,
    @LastModifiedDate @Column(value = "UPDATED_AT") LocalDateTime updatedAt
) {

    public BookReviewCategoryEntity(Long categoryId, Long bookReviewId) {
        this(null, categoryId, bookReviewId, null, null);
    }
}
