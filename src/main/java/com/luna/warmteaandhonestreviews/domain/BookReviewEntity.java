package com.luna.warmteaandhonestreviews.domain;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(value = "BOOK_REVIEW")
public record BookReviewEntity(
    @Id @Column(value = "BOOK_REVIEW_ID") Long id,
    @Column(value = "USER_ID") Long userId,
    @Column(value = "TITLE") String title,
    @Column(value = "SLUG") String slug,
    @Column(value = "AUTHOR") String author,
    @Column(value = "RATING") Double rating,
    @Column(value = "PAGE") Integer page,
    @Column(value = "LANGUAGE") String language,
    @Column(value = "PUBLISHED_AT") LocalDateTime publishedAt,
    @Column(value = "COVER_IMAGE_NAME") String coverImageName,
    @Column(value = "COVER_IMAGE_URL") String coverImageUrl,
    @Column(value = "CONTENTS") String contents,
    @Column(value = "EXCERPT") String excerpt,
    @CreatedDate @Column(value = "CREATED_AT") LocalDateTime createdAt,
    @LastModifiedDate @Column(value = "UPDATED_AT") LocalDateTime updatedAt
) {

    public BookReviewEntity(
        Long userId,
        String title,
        String slug,
        String author,
        Double rating,
        Integer page,
        String language,
        LocalDateTime publishedAt,
        String coverImageName,
        String coverImageUrl,
        String contents,
        String excerpt
    ) {
        this(null,
            userId,
            title,
            slug,
            author,
            rating,
            page,
            language,
            publishedAt,
            coverImageName,
            coverImageUrl,
            contents,
            excerpt,
            null,
            null);
    }

    public BookReviewEntity withUserId(Long userId) {
        return new BookReviewEntity(
            userId,
            title,
            slug,
            author,
            rating,
            page,
            language,
            publishedAt,
            coverImageName,
            coverImageUrl,
            contents,
            excerpt
        );
    }
}
