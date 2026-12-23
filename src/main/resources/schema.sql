CREATE TABLE IF NOT EXISTS USERS(
    USER_ID    NUMBER generated as identity (cache 10)
        constraint USERS_PK
            primary key,
    USERNAME   VARCHAR(100)  not null,
    PASSWORD   VARCHAR(1000) not null,
    ROLE       VARCHAR(30),
    CREATED_AT TIMESTAMP(6),
    UPDATED_AT TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS CATEGORIES(
    CATEGORY_ID NUMBER generated as identity (cache 10)
        constraint CATEGORIES_PK
            primary key,
    NAME        VARCHAR(500) not null,
    CREATED_AT  TIMESTAMP(6),
    UPDATED_AT  TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS BOOK_REVIEW(
    BOOK_REVIEW_ID   NUMBER generated as identity (cache 10)
        constraint BOOK_REVIEW_PK
            primary key,
    USER_ID          NUMBER
        constraint BOOK_REVIEW_USER_FK
            references USERS,
    TITLE            VARCHAR(255) not null,
    SLUG             VARCHAR(255),
    AUTHOR           VARCHAR(100),
    RATING           FLOAT,
    PAGE             NUMBER,
    LANGUAGE         VARCHAR(50),
    PUBLISHED_AT     TIMESTAMP(6),
    COVER_IMAGE_NAME VARCHAR(255),
    COVER_IMAGE_URL  VARCHAR(2000),
    CONTENTS         CLOB,
    EXCERPT          CLOB,
    CREATED_AT       TIMESTAMP(6),
    UPDATED_AT       TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS BOOK_REVIEW_CATEGORY(
    BOOK_REVIEW_CATEGORY_ID NUMBER generated as identity (cache 10)
        constraint BOOK_REVIEW_CATEGORY_PK
            primary key,
    CATEGORY_ID             NUMBER not null
        constraint BOOK_REVIEW_CATEGORY_CATEGORY_ID_FK
            references CATEGORIES,
    BOOK_REVIEW_ID          NUMBER not null
        constraint BOOK_REVIEW_CATEGORY_BOOK_REVIEW_ID_FK
            references BOOK_REVIEW,
    CREATED_AT              TIMESTAMP(6),
    UPDATED_AT              TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS BOOK_REVIEW_LIKE
(
    BOOK_REVIEW_LIKE_ID NUMBER generated as identity (cache 10)
        constraint BOOK_REVIW_LIKE_PK
            primary key,
    BOOK_REVIEW_ID      NUMBER
        constraint BOOK_REVIW_LIKE_REVIEW_ID_FK
            references BOOK_REVIEW,
    LIKES               NUMBER,
    CREATED_AT          TIMESTAMP(6),
    UPDATED_AT          TIMESTAMP(6)
);