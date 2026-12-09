package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

@Repository
public interface BookReviewRepository extends
    ListCrudRepository<BookReviewEntity, Long>,
    ListPagingAndSortingRepository<BookReviewEntity, Long>,
    BookReviewRepositoryCustom {

    Page<BookReviewEntity> findAllByUserId(Long userId, Pageable pageable);

    Optional<BookReviewEntity> findByUserIdAndId(Long userId, Long id);

    Optional<BookReviewEntity> findByTitle(String title);

    List<BookReviewEntity> findTop6ByOrderByCreatedAtDesc();

    @Query("""
         SELECT br.* 
         FROM BOOK_REVIEW br
         WHERE EXISTS (
             SELECT 1
             FROM BOOK_REVIEW_CATEGORY brc
             JOIN CATEGORIES c ON c.CATEGORY_ID = brc.CATEGORY_ID
             WHERE brc.BOOK_REVIEW_ID = br.BOOK_REVIEW_ID
               AND c.NAME IN (:categories)
         )
         ORDER BY br.BOOK_REVIEW_ID DESC
         OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
        """)
    List<BookReviewEntity> findPageByCategories(
        @Param("categories") List<String> categories,
        @Param("offset") long offset,
        @Param("limit") int limit
    );

    @Query("""
         SELECT br.* 
         FROM BOOK_REVIEW br 
         ORDER BY br.BOOK_REVIEW_ID DESC
         OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
        """)
    List<BookReviewEntity> findPage(
        @Param("offset") long offset,
        @Param("limit") int limit
    );

    @Query("""
        SELECT COUNT(*) 
        FROM BOOK_REVIEW br
        WHERE EXISTS (
            SELECT 1
            FROM BOOK_REVIEW_CATEGORY brc
            JOIN CATEGORIES c ON c.CATEGORY_ID = brc.CATEGORY_ID
            WHERE brc.BOOK_REVIEW_ID = br.BOOK_REVIEW_ID
              AND c.NAME IN (:categories)
        )
        """)
    long countByCategories(@Param("categories") List<String> categories);

    @Query("""
        SELECT COUNT(*) 
        FROM BOOK_REVIEW
        """)
    long countAll();

    default Page<BookReviewEntity> findAllByCategories(List<String> categories, Pageable pageable) {
        List<BookReviewEntity> content;
        if (categories == null || categories.isEmpty()) {
            content = findPage(pageable.getOffset(), pageable.getPageSize());
            return PageableExecutionUtils.getPage(content, pageable, this::countAll);
        }
        content = findPageByCategories(categories, pageable.getOffset(), pageable.getPageSize());

        return PageableExecutionUtils.getPage(content, pageable,
            () -> countByCategories(categories));
    }

    @Query("""
        SELECT * FROM BOOK_REVIEW
        ORDER BY CREATED_AT DESC, BOOK_REVIEW_ID DESC
        FETCH FIRST :limit ROWS ONLY
        """)
    List<BookReviewEntity> findFirstReviews(@Param("limit") int limit);

    @Query("""
        SELECT * FROM BOOK_REVIEW
        WHERE CREATED_AT < :createdAt
           OR (CREATED_AT = :createdAt AND BOOK_REVIEW_ID < :id)
        ORDER BY CREATED_AT DESC, BOOK_REVIEW_ID DESC
        FETCH FIRST :limit ROWS ONLY
        """)
    List<BookReviewEntity> findReviewsAfter(@Param("createdAt") LocalDateTime createdAt,
        @Param("id") long id,
        @Param("limit") int limit);

    // same signature (ObjectId -> Long) and same "either null means first page" behavior as before
    default List<BookReviewEntity> findReviews(
        @Nullable Long id,
        @Nullable Instant createdAt,
        @NonNull Integer limit
    ) {
        if (id == null || createdAt == null) {
            return findFirstReviews(limit);
        }
        return findReviewsAfter(LocalDateTime.ofInstant(createdAt, ZoneOffset.UTC), id, limit);
    }
}
