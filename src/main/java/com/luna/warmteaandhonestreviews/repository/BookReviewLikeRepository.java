package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewLikeEntity;
import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookReviewLikeRepository extends ListCrudRepository<BookReviewLikeEntity, Long>,
    ListPagingAndSortingRepository<BookReviewLikeEntity, Long> {

    @Query("SELECT * FROM book_review_like ORDER BY BOOK_REVIEW_LIKE_ID DESC FETCH FIRST 1 ROW ONLY;")
    Optional<BookReviewLikeEntity> findFirstOrderById();

    @Query("SELECT * FROM book_review_like WHERE book_review_id = :bookReviewId")
    Optional<BookReviewLikeEntity> findByBookReviewId(@Param("bookReviewId") Long bookReviewId);

    @Query("UPDATE BOOK_REVIEW_LIKE SET likes = likes + 1, updated_at = current_timestamp WHERE BOOK_REVIEW_ID = :book_review_id")
    @Modifying
    int incrementLikes(@Param("book_review_id") Long bookReviewId);
}
