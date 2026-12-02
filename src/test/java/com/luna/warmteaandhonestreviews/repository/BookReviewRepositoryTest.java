package com.luna.warmteaandhonestreviews.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.luna.warmteaandhonestreviews.AbstractTest;
import com.luna.warmteaandhonestreviews.config.JdbcDBConfig;
import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.UserEntity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.simple.JdbcClient;

@Import({JdbcDBConfig.class})
@DataJdbcTest
@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookReviewRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(BookReviewRepositoryTest.class);

    @Autowired
    BookReviewRepository bookReviewRepository;
    @Autowired
    BookReviewRepositoryCustom bookReviewRepositoryCustom;
    @Autowired
    JdbcClient jdbcClient;

    private BookReviewEntity bookReview;

    @Order(1)
    @Test
    void saveTest() {
        // given
        BookReviewEntity bookReview1 = AbstractTest.bookReview1;
        // when
        BookReviewEntity saved = bookReviewRepository.save(bookReview1);

        //then
        log.info("saved={}", saved);
        assertThat(saved).isNotNull();
        assertThat(saved.title()).isEqualTo(bookReview1.title());
        assertThat(saved.author()).isEqualTo(bookReview1.author());
        assertThat(saved.rating()).isEqualTo(bookReview1.rating());
        assertThat(saved.userId()).isEqualTo(bookReview1.userId());
        assertThat(saved.coverImageName()).isEqualTo(bookReview1.coverImageName());
        assertThat(saved.excerpt()).isEqualTo(bookReview1.excerpt());

        bookReview = saved;
    }

    @Order(2)
    @Test
    void findByAdminUserIdTest() {
        // given
        UserEntity adminUser1 = AbstractTest.adminUser1;

        List<BookReviewEntity> list = new ArrayList<>();
        list.add(AbstractTest.bookReview1);
        list.add(AbstractTest.bookReview2);

        // when
        bookReviewRepository.saveAll(list);
        Page<BookReviewEntity> reviews = bookReviewRepository.findAllByUserId(
            adminUser1.id(),
            PageRequest.of(0, 30));

        // then
        assertThat(reviews.getTotalElements()).isEqualTo(2);
        assertThat(reviews.getContent()).hasSameElementsAs(list);
    }

    @Order(3)
    @Test
    void findTop6SortedByCreatedAtTest() {
        //given

        //when
        List<BookReviewEntity> reviews = bookReviewRepository.findTop6ByOrderByCreatedAtDesc();

        //then
        log.info("reviews={}", reviews);
    }

    @Order(4)
    @Test
    void findReviewsWithCursorTest() {
        //given
        Instant instant = Instant.parse("2026-05-01T09:02:10.425Z");
        Long id = 1L;

        //when
        List<BookReviewEntity> reviews = bookReviewRepository.findReviews(id,
            instant,
            3);

        //then
        assertThat(reviews).hasSizeLessThan(4);
        log.info("reviews={}", reviews);
    }

    @Order(5)
    @Test
    void findAllByCategoriesTest() {
        //given
        String category = "Fiction";
//        String category = null;
        //when
        Page<BookReviewEntity> reviews = bookReviewRepositoryCustom.getBookReviews(
            category,
            PageRequest.of(0, 6));

        //then
        log.info("reviews={}", reviews.getContent());
        assertThat(reviews.getTotalElements()).isGreaterThan(0);
    }

    @Order(10)
    @Test
    void updateById() {
        //given
        log.info("Before: {}", bookReview.title());
        //when
        BookReviewEntity update = bookReviewRepositoryCustom.update(
            bookReview.id(),
            "updated title",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        //then
        assertThat(update).isNotNull();
        log.info("After: {}", update.title());
        assertThat(update.title()).isEqualTo("updated title");
    }

    @Order(100)
    @Test
    void deleteCategoryTest() {
        //given

        //when
        bookReviewRepository.delete(bookReview);

        //then
    }
}
