package com.luna.warmteaandhonestreviews.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.luna.warmteaandhonestreviews.config.JdbcDBConfig;
import com.luna.warmteaandhonestreviews.domain.BookReviewLikeEntity;
import com.luna.warmteaandhonestreviews.repository.BookReviewLikeRepository;
import com.luna.warmteaandhonestreviews.repository.BookReviewRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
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
import org.springframework.transaction.annotation.Transactional;

@Disabled
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JdbcDBConfig.class, ReviewService.class})
@DataJdbcTest
@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReviewServiceTest {

    private static final Logger log = LoggerFactory.getLogger(ReviewServiceTest.class);
    @Autowired
    BookReviewLikeRepository bookReviewLikeRepository;
    @Autowired
    BookReviewRepository bookReviewRepository;
    @Autowired
    ReviewService reviewService;


    @Test
    @Transactional
    void incrementLikesTest() {
        //given
        BookReviewLikeEntity bookReviewLikeEntity = bookReviewLikeRepository.findFirstOrderById()
            .orElseThrow();
        log.info("bookReviewLikeEntity: {}", bookReviewLikeEntity);

        //when
        reviewService.likeReview(bookReviewLikeEntity.bookReviewId());

        //then
        Optional<BookReviewLikeEntity> maybe = bookReviewLikeRepository.findById(
            bookReviewLikeEntity.id());
        assertThat(maybe).isPresent();
        assertThat(maybe.get().likes()).isEqualTo(bookReviewLikeEntity.likes() + 1);
    }

    @Test
    @Transactional
    void concurrentIncrementLikesTest() {
        //given
        BookReviewLikeEntity bookReviewLikeEntity = bookReviewLikeRepository.findFirstOrderById()
            .orElseThrow();

        //when
        try (ExecutorService executor = Executors.newFixedThreadPool(100)) {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                tasks.add(() -> {
                    reviewService.likeReview(bookReviewLikeEntity.bookReviewId());
                    return "success";
                }); // Return a String
            }

            List<Future<String>> futures = executor.invokeAll(tasks);
            for (Future<String> future : futures) {
                String result = future.get();
                System.out.println(result);
            }
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }

        //then
        Optional<BookReviewLikeEntity> maybe = bookReviewLikeRepository.findById(
            bookReviewLikeEntity.id());
        assertThat(maybe).isPresent();
        log.info("book review likes(): {}", maybe.get().likes());
        assertThat(maybe.get().likes()).isEqualTo(bookReviewLikeEntity.likes() + 100);
    }
}
