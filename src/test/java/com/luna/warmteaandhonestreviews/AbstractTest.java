package com.luna.warmteaandhonestreviews;

import com.luna.warmteaandhonestreviews.auth.RoleEnum;
import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import com.luna.warmteaandhonestreviews.domain.UserEntity;
import java.time.LocalDateTime;

public class AbstractTest {

    public static UserEntity adminUser1 = new UserEntity(
        "test1",
        "1234",
        RoleEnum.ADMIN.getRole());
    public static UserEntity adminUser2 = new UserEntity(
        "NilKim",
        "1234",
        RoleEnum.ADMIN.getRole());
    public static CategoryEntity categoryEntity1 = new CategoryEntity("Fiction");
    public static BookReviewEntity bookReview1 = new BookReviewEntity(
        1L,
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
        "excerpt1");
    public static BookReviewEntity bookReview2 = new BookReviewEntity(
        1L,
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
        "excerpt2");
}
