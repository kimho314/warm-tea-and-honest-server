package com.luna.warmteaandhonestreviews;

import com.luna.warmteaandhonestreviews.auth.RoleEnum;
import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.UserEntity;
import java.time.LocalDateTime;

public class AbstractTest {

    public static UserEntity adminUser1 = new UserEntity(1L,
        "test1",
        "1234",
        RoleEnum.ADMIN.getRole(),
        LocalDateTime.now(),
        LocalDateTime.now());
    public static UserEntity adminUser2 = new UserEntity(2L,
        "NilKim",
        "1234",
        RoleEnum.ADMIN.getRole(),
        LocalDateTime.now(),
        LocalDateTime.now());
    public static BookReviewEntity bookReview1 = new BookReviewEntity(1L,
        adminUser1.id(),
        "title1",
        "title1",
        "author1",
        4.3,
        300,
        "English",
        LocalDateTime.now(),
        "/image1",
        "https://warm-tea-and-honest.s3.eu-west-2.amazonaws.com/dev/wheelie-awkward-romance.jpg",
        "contents1",
        "excerpt1",
        LocalDateTime.now(),
        LocalDateTime.now());
    public static BookReviewEntity bookReview2 = new BookReviewEntity(2L,
        adminUser1.id(),
        "title2",
        "title2",
        "author2",
        4.0,
        200,
        "English",
        LocalDateTime.now(),
        "/image2",
        "https://warm-tea-and-honest.s3.eu-west-2.amazonaws.com/dev/wheelie-awkward-romance.jpg",
        "contents2",
        "excerpt2",
        LocalDateTime.now(),
        LocalDateTime.now());
}
