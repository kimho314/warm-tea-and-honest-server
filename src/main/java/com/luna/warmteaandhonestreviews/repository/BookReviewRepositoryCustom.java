package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookReviewRepositoryCustom {

    Page<BookReviewEntity> getBookReviews(String category, Pageable pageable);

    BookReviewEntity update(@NonNull Long id,
        @Nullable String title,
        @Nullable String author,
        @Nullable Double rating,
        @Nullable String contents,
        @Nullable String publishedAt,
        @Nullable Integer page,
        @Nullable String language,
        @Nullable String excerpt,
        @Nullable String imageUrl);
}
