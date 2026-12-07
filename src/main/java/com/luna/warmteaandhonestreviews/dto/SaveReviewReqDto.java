package com.luna.warmteaandhonestreviews.dto;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public record SaveReviewReqDto(Long adminUserId,
                               String title,
                               String author,
                               Double rating,
                               Integer page,
                               String language,
                               List<String> categories,
                               LocalDate publishedAt,
                               String excerpt,
                               String coverImage,
                               String contents,
                               String imageUrl) {

    public BookReviewEntity toEntity() {
        return new BookReviewEntity(
            adminUserId,
            title,
            title,
            author,
            rating,
            page,
            language,
            publishedAt.atStartOfDay(ZoneOffset.UTC).toLocalDateTime(),
            coverImage,
            imageUrl,
            contents,
            excerpt
        );
    }
}
