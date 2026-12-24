package com.luna.warmteaandhonestreviews.domain;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(value = "BOOK_REVIEW_LIKE")
public record BookReviewLikeEntity(
    @Id @Column("BOOK_REVIEW_LIKE_ID") Long id,
    @Column("BOOK_REVIEW_ID") Long bookReviewId,
    @Column("LIKES") Long likes,
    @CreatedDate @Column(value = "CREATED_AT") LocalDateTime createdAt,
    @LastModifiedDate @Column(value = "UPDATED_AT") LocalDateTime updatedAt
) {

    public BookReviewLikeEntity(Long bookReviewId) {
        this(null, bookReviewId, 0L, null, null);
    }
}
