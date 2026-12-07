package com.luna.warmteaandhonestreviews.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.luna.warmteaandhonestreviews.AbstractTest;
import com.luna.warmteaandhonestreviews.TestcontainersConfig;
import com.luna.warmteaandhonestreviews.config.JdbcDBConfig;
import com.luna.warmteaandhonestreviews.domain.BookReviewCategoryEntity;
import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import com.luna.warmteaandhonestreviews.domain.UserEntity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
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
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JdbcDBConfig.class, TestcontainersConfig.class})
@DataJdbcTest
@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class BookReviewRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(BookReviewRepositoryTest.class);

    @Autowired
    BookReviewRepository bookReviewRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    BookReviewCategoryRepository bookReviewCategoryRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    JdbcClient jdbcClient;

    private BookReviewEntity bookReview;
    private UserEntity adminUser;
    private CategoryEntity categoryEntity;

    @AfterAll
    void cleanUp() {

        bookReviewCategoryRepository.deleteAll();
        bookReviewRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Order(1)
    @Test
    void saveTest() {
        // given
        UserEntity adminUser1 = AbstractTest.adminUser1;
        UserEntity savedAdminUser = userRepository.save(adminUser1);
        BookReviewEntity bookReview1 = AbstractTest.bookReview1;
        bookReview1 = bookReview1.withUserId(savedAdminUser.id());
        CategoryEntity categoryEntity1 = AbstractTest.categoryEntity1;
        CategoryEntity savedCategory = categoryRepository.save(categoryEntity1);

        // when
        BookReviewEntity saved = bookReviewRepository.save(bookReview1);
        BookReviewCategoryEntity bookReviewCategoryEntity = new BookReviewCategoryEntity(
            savedCategory.id(),
            saved.id()
        );
        bookReviewCategoryRepository.save(bookReviewCategoryEntity);

        //then
        log.info("saved={}", saved);
        assertThat(saved.id()).isNotNull();
        assertThat(saved.title()).isEqualTo(bookReview1.title());
        assertThat(saved.author()).isEqualTo(bookReview1.author());
        assertThat(saved.rating()).isEqualTo(bookReview1.rating());
        assertThat(saved.userId()).isEqualTo(bookReview1.userId());
        assertThat(saved.coverImageName()).isEqualTo(bookReview1.coverImageName());
        assertThat(saved.excerpt()).isEqualTo(bookReview1.excerpt());

        bookReview = saved;
        adminUser = savedAdminUser;
        categoryEntity = savedCategory;
    }

    @Order(2)
    @Test
    void findByAdminUserIdTest() {
        // given
        log.info("user={}", adminUser);
        long count = userRepository.count();
        log.info("user count={}", count);

        // when
        Page<BookReviewEntity> reviews = bookReviewRepository.findAllByUserId(
            adminUser.id(),
            PageRequest.of(0, 30));

        // then
        assertThat(reviews.getTotalElements()).isEqualTo(1);
    }

    @Order(3)
    @Test
    void findTop6SortedByCreatedAtTest() {
        //given

        //when
        List<BookReviewEntity> reviews = bookReviewRepository.findTop6ByOrderByCreatedAtDesc();

        //then
        log.info("reviews={}", reviews);
        assertThat(reviews).hasSizeBetween(1, 6);
    }

    @Order(4)
    @Test
    void findReviewsWithCursorTest() {
        //given
        Instant instant = Instant.parse("2026-05-01T09:02:10.425Z");

        //when
        List<BookReviewEntity> reviews = bookReviewRepository.findReviews(
            bookReview.id(),
            instant,
            3);

        //then
        assertThat(reviews).isNotNull();
        assertThat(reviews).hasSizeLessThan(4);
        log.info("reviews={}", reviews);
    }

    @Order(5)
    @Test
    void findAllByCategoriesTest() {
        //given
        String category = categoryEntity.name();

        //when
        Page<BookReviewEntity> reviews = bookReviewRepository.getBookReviews(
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
        BookReviewEntity update = bookReviewRepository.update(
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
}
