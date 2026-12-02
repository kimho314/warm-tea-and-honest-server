package com.luna.warmteaandhonestreviews.dto;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;

public record UpdateReviewRespDto(Long id) {

    public static UpdateReviewRespDto of(BookReviewEntity bookReviewEntity) {
        return new UpdateReviewRespDto(bookReviewEntity.id());
    }
}
