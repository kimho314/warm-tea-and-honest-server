package com.luna.warmteaandhonestreviews.dto;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import java.time.LocalDate;
import java.util.List;

public record ReviewDto(Long id,
                        Long adminUserId,
                        String title,
                        String slug,
                        String author,
                        Double rating,
                        Integer page,
                        String language,
                        List<String> categories,
                        LocalDate publishedAt,
                        LocalDate createdAt,
                        String coverImage,
                        String excerpt,
                        String content,
                        String imageUrl) {

    public static ReviewDto of(BookReviewEntity bookReviewEntity, List<CategoryEntity> categories) {
        return new ReviewDto(bookReviewEntity.id(),
            bookReviewEntity.userId(),
            bookReviewEntity.title(),
            bookReviewEntity.slug(),
            bookReviewEntity.author(),
            bookReviewEntity.rating(),
            bookReviewEntity.page(),
            bookReviewEntity.language(),
            categories.stream().map(CategoryEntity::name).toList(),
            bookReviewEntity.publishedAt().toLocalDate(),
            bookReviewEntity.createdAt().toLocalDate(),
            bookReviewEntity.coverImageName(),
            bookReviewEntity.excerpt(),
            bookReviewEntity.contents(),
            bookReviewEntity.coverImageUrl());
    }

    public static ReviewDto of2(BookReviewEntity bookReviewEntity, List<String> categories) {
        return new ReviewDto(bookReviewEntity.id(),
            bookReviewEntity.userId(),
            bookReviewEntity.title(),
            bookReviewEntity.slug(),
            bookReviewEntity.author(),
            bookReviewEntity.rating(),
            bookReviewEntity.page(),
            bookReviewEntity.language(),
            categories,
            bookReviewEntity.publishedAt().toLocalDate(),
            bookReviewEntity.createdAt().toLocalDate(),
            bookReviewEntity.coverImageName(),
            bookReviewEntity.excerpt(),
            bookReviewEntity.contents(),
            bookReviewEntity.coverImageUrl());
    }
}
