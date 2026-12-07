package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

public class BookReviewRepositoryCustomImpl implements BookReviewRepositoryCustom {

    private static final Map<String, String> SORTABLE = Map.of(
        "id", "br.BOOK_REVIEW_ID",
        "title", "br.TITLE",
        "author", "br.AUTHOR",
        "rating", "br.RATING",
        "page", "br.PAGE",
        "language", "br.LANGUAGE",
        "publishedAt", "br.PUBLISHED_AT",
        "createdAt", "br.CREATED_AT");

    private final NamedParameterJdbcTemplate jdbc;
    private final JdbcAggregateOperations aggregates;

    public BookReviewRepositoryCustomImpl(
        NamedParameterJdbcTemplate jdbc,
        JdbcAggregateOperations aggregates
    ) {
        this.jdbc = jdbc;
        this.aggregates = aggregates;
    }

    @Override
    public Page<BookReviewEntity> getBookReviews(String category, Pageable pageable) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String where = "";
        if (category != null && !category.isBlank()) {
            where = """
                WHERE EXISTS (
                    SELECT 1 FROM BOOK_REVIEW_CATEGORY brc
                    JOIN CATEGORIES c ON c.CATEGORY_ID = brc.CATEGORY_ID
                    WHERE brc.BOOK_REVIEW_ID = br.BOOK_REVIEW_ID AND c.NAME = :category)
                """;
            params.addValue("category", category);
        }

        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM BOOK_REVIEW br " + where, params,
            Long.class);
        if (total == null || total == 0) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        params.addValue("offset", pageable.getOffset());
        params.addValue("limit", pageable.getPageSize());
        List<Long> ids = jdbc.queryForList(
            "SELECT br.BOOK_REVIEW_ID FROM BOOK_REVIEW br " + where + orderBy(pageable.getSort())
                + " OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY",
            params, Long.class);

        // load aggregates (including categories), then restore the SQL order
        Map<Long, BookReviewEntity> byId = aggregates.findAllById(ids, BookReviewEntity.class)
            .stream()
            .collect(Collectors.toMap(BookReviewEntity::id, Function.identity()));
        List<BookReviewEntity> content = ids.stream().map(byId::get).filter(Objects::nonNull)
            .toList();

        return new PageImpl<>(content, pageable, total);
    }

    private static String orderBy(Sort sort) {
        List<String> parts = new ArrayList<>();
        for (Sort.Order order : sort) {
            String column = SORTABLE.get(order.getProperty());
            if (column == null) {
                throw new IllegalArgumentException(
                    "Unsupported sort property: " + order.getProperty());
            }
            parts.add(column + (order.isAscending() ? " ASC" : " DESC"));
        }
        if (parts.isEmpty()) {
            parts.add("br.CREATED_AT DESC");   // default when the caller passes no sort
        }
        parts.add("br.BOOK_REVIEW_ID DESC");   // tiebreaker for stable pages
        return " ORDER BY " + String.join(", ", parts);
    }

    @Override
    @Transactional
    public BookReviewEntity update(
        @NonNull Long id,
        @Nullable String title,
        @Nullable String author,
        @Nullable Double rating,
        @Nullable String contents,
        @Nullable String publishedAt,
        @Nullable Integer page,
        @Nullable String language,
        @Nullable String excerpt,
        @Nullable String imageUrl
    ) {
        long reviewId = id;
        List<String> sets = new ArrayList<>();
        MapSqlParameterSource params = new MapSqlParameterSource("id", reviewId);

        setIfPresent(sets, params, "TITLE", "title", title);
        setIfPresent(sets, params, "AUTHOR", "author", author);
        setIfPresent(sets, params, "RATING", "rating", rating);
        setIfPresent(sets, params, "CONTENTS", "contents", contents);
        setIfPresent(sets, params, "PUBLISHED_AT", "publishedAt",
            publishedAt == null ? null : LocalDate.parse(publishedAt).atStartOfDay());
        setIfPresent(sets, params, "PAGE", "page", page);
        setIfPresent(sets, params, "LANGUAGE", "language", language);
        setIfPresent(sets, params, "EXCERPT", "excerpt", excerpt);
        setIfPresent(sets, params, "COVER_IMAGE_URL", "imageUrl", imageUrl);
        setIfPresent(sets, params, "UPDATED_AT", "updatedAt", LocalDateTime.now(ZoneOffset.UTC));

        int rows = jdbc.update(
            "UPDATE BOOK_REVIEW SET " + String.join(", ", sets) + " WHERE BOOK_REVIEW_ID = :id",
            params);
        return rows == 0 ? null : aggregates.findById(reviewId, BookReviewEntity.class);
    }

    private static void setIfPresent(
        List<String> sets,
        MapSqlParameterSource params,
        String column,
        String param,
        Object value
    ) {
        if (value != null) {
            sets.add(column + " = :" + param);
            params.addValue(param, value);
        }
    }
}
