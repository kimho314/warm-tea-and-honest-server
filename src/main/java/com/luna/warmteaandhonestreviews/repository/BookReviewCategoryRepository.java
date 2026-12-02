package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewCategoryEntity;
import java.util.List;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookReviewCategoryRepository extends
    ListCrudRepository<BookReviewCategoryEntity, Long>,
    ListPagingAndSortingRepository<BookReviewCategoryEntity, Long> {

    List<BookReviewCategoryEntity> findAllByBookReviewId(Long bookReviewId);
}
