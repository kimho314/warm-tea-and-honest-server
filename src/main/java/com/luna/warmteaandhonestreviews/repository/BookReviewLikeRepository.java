package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.BookReviewLikeEntity;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookReviewLikeRepository extends ListCrudRepository<BookReviewLikeEntity, Long>,
    ListPagingAndSortingRepository<BookReviewLikeEntity, Long> {

}
