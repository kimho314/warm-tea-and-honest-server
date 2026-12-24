package com.luna.warmteaandhonestreviews.service;

import com.luna.warmteaandhonestreviews.domain.BookReviewCategoryEntity;
import com.luna.warmteaandhonestreviews.domain.BookReviewEntity;
import com.luna.warmteaandhonestreviews.domain.BookReviewLikeEntity;
import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import com.luna.warmteaandhonestreviews.dto.GetCategoriesByIdsDto;
import com.luna.warmteaandhonestreviews.dto.GetReviewsRespDto;
import com.luna.warmteaandhonestreviews.dto.ReviewDto;
import com.luna.warmteaandhonestreviews.dto.SaveReviewReqDto;
import com.luna.warmteaandhonestreviews.dto.SaveReviewRespDto;
import com.luna.warmteaandhonestreviews.dto.UpdateReviewRespDto;
import com.luna.warmteaandhonestreviews.exception.ReviewNotFoundException;
import com.luna.warmteaandhonestreviews.repository.BookReviewCategoryRepository;
import com.luna.warmteaandhonestreviews.repository.BookReviewLikeRepository;
import com.luna.warmteaandhonestreviews.repository.BookReviewRepository;
import com.luna.warmteaandhonestreviews.repository.CategoryRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {


    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);
    private final BookReviewRepository bookReviewRepository;
    private final BookReviewCategoryRepository bookReviewCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final BookReviewLikeRepository bookReviewLikeRepository;

    public ReviewService(
        BookReviewRepository bookReviewRepository,
        BookReviewCategoryRepository bookReviewCategoryRepository,
        CategoryRepository categoryRepository,
        BookReviewLikeRepository bookReviewLikeRepository
    ) {
        this.bookReviewRepository = bookReviewRepository;
        this.bookReviewCategoryRepository = bookReviewCategoryRepository;
        this.categoryRepository = categoryRepository;
        this.bookReviewLikeRepository = bookReviewLikeRepository;
    }

    @Transactional(readOnly = true)
    public ReviewDto getReview(@NonNull Long reviewId) {
        BookReviewEntity bookReview = bookReviewRepository.findById(reviewId)
            .orElseThrow(
                () -> new ReviewNotFoundException("Review not found with id: " + reviewId));

        Map<Long, List<String>> categoriesMap = getCategoriesMap(bookReview);

        return ReviewDto.of2(bookReview, categoriesMap.getOrDefault(bookReview.id(), List.of()));
    }

    private @NonNull Map<Long, List<String>> getCategoriesMap(BookReviewEntity bookReview) {
        return categoryRepository.findCategoriesById(
                bookReview.id())
            .stream()
            .collect(Collectors.groupingBy(GetCategoriesByIdsDto::reviewId,
                Collectors.mapping(GetCategoriesByIdsDto::name, Collectors.toList())));
    }

    @Transactional(readOnly = true)
    public GetReviewsRespDto getReviews(
        @NonNull Integer page,
        @NonNull Integer offset
    ) {
        Page<BookReviewEntity> bookReviewEntities = bookReviewRepository.findAll(
            PageRequest.of(page, offset)
        );

        List<BookReviewEntity> content = bookReviewEntities.getContent();
        Map<Long, List<String>> categoriesMap = getCategoriesMap(content);
        List<ReviewDto> reviewDtos = content
            .stream()
            .map(
                entity -> ReviewDto.of2(entity, categoriesMap.getOrDefault(entity.id(), List.of())))
            .toList();

        return new GetReviewsRespDto(
            reviewDtos,
            bookReviewEntities.getTotalElements(),
            bookReviewEntities.getNumber(),
            bookReviewEntities.getSize()
        );
    }


    public GetReviewsRespDto getReviews(
        @NonNull Integer page,
        @NonNull Integer offset,
        @Nullable String category
    ) {
        List<String> categorySearch = createCategorySearch(category);
        Page<BookReviewEntity> bookReviewEntities = bookReviewRepository.findAllByCategories(
            categorySearch,
            PageRequest.of(page, offset, Sort.by("createdAt").descending())
        );

        Map<Long, List<String>> categoriesMap = getCategoriesMap(bookReviewEntities.getContent());
        List<ReviewDto> list = bookReviewEntities.stream()
            .map(it -> ReviewDto.of2(it, categoriesMap.getOrDefault(it.id(), List.of())))
            .toList();

        return new GetReviewsRespDto(list,
            bookReviewEntities.getTotalElements(),
            bookReviewEntities.getNumber(),
            bookReviewEntities.getSize());
    }

    private @NonNull Map<Long, List<String>> getCategoriesMap(
        List<BookReviewEntity> bookReviewEntities
    ) {
        return categoryRepository.findAllCategoriesByIds(
                bookReviewEntities.stream().map(BookReviewEntity::id).toList())
            .stream()
            .collect(Collectors.groupingBy(GetCategoriesByIdsDto::reviewId,
                Collectors.mapping(GetCategoriesByIdsDto::name, Collectors.toList())));
    }

    private static @NonNull List<String> createCategorySearch(@Nullable String category) {
        List<String> categorySearch = new ArrayList<>();
        if (category != null) {
            String[] split = category.split(",");
            categorySearch.addAll(Arrays.asList(split));
        }
        return categorySearch;
    }


    @Transactional
    public SaveReviewRespDto save(@NonNull SaveReviewReqDto saveReviewReqDto) {
        List<Long> categoryIds = checkCategoriesExist(saveReviewReqDto);

        BookReviewEntity saved = bookReviewRepository.save(saveReviewReqDto.toEntity());
        bookReviewLikeRepository.save(new BookReviewLikeEntity(saved.id()));
        for (Long categoryId : categoryIds) {
            bookReviewCategoryRepository.save(new BookReviewCategoryEntity(
                    saved.id(),
                    categoryId
                )
            );
        }

        return new SaveReviewRespDto(saved.id());
    }

    private @NonNull List<Long> checkCategoriesExist(@NonNull SaveReviewReqDto saveReviewReqDto) {
        List<Long> categoryIds = new ArrayList<>();
        for (String category : saveReviewReqDto.categories()) {
            if (categoryRepository.existsByName(category)) {
                continue;
            }
            CategoryEntity saved = categoryRepository.save(new CategoryEntity(category));
            categoryIds.add(saved.id());
        }
        return categoryIds;
    }

    @Transactional(readOnly = true)
    public Optional<ReviewDto> getByTitle(@NonNull String title) {
        Optional<BookReviewEntity> bookReviewEntityOptional = bookReviewRepository.findByTitle(
            title);
        if (bookReviewEntityOptional.isEmpty()) {
            return Optional.empty();
        }
        BookReviewEntity bookReviewEntity = bookReviewEntityOptional.get();
        List<BookReviewCategoryEntity> bookReviewCategories = bookReviewCategoryRepository.findAllByBookReviewId(
            bookReviewEntity.id());
        List<CategoryEntity> categories = categoryRepository.findAllByIds(
            bookReviewCategories.stream().map(BookReviewCategoryEntity::categoryId).toList());
        return Optional.of(ReviewDto.of(bookReviewEntity, categories));
    }

    @Transactional(readOnly = true)
    public Optional<ReviewDto> getById(@NonNull Long id) {
        BookReviewEntity bookReviewEntity = bookReviewRepository.findById(id)
            .orElseThrow(() -> new ReviewNotFoundException("Review not found with id: " + id));
        List<BookReviewCategoryEntity> bookReviewCategories = bookReviewCategoryRepository.findAllByBookReviewId(
            bookReviewEntity.id());
        List<CategoryEntity> categories = categoryRepository.findAllByIds(
            bookReviewCategories.stream().map(BookReviewCategoryEntity::bookReviewCategoryId)
                .toList());

        return Optional.of(ReviewDto.of(bookReviewEntity, categories));
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> getRecentReviews(@NonNull String sort) {
        List<BookReviewEntity> recentReviews = bookReviewRepository.findTop6ByOrderByCreatedAtDesc();

        Map<Long, List<String>> categoriesMap = getCategoriesMap(recentReviews);

        return recentReviews.stream()
            .map(it -> ReviewDto.of2(it, categoriesMap.getOrDefault(it.id(), List.of())))
            .toList();
    }

    @Transactional
    public void deleteReview(Long id) {
        if (!bookReviewRepository.existsById(id)) {
            log.info("Review not found with id: {}", id);
            return;
        }
        bookReviewRepository.deleteById(id);
    }

    public UpdateReviewRespDto update(
        @NonNull Long id,
        @Nullable String title,
        @Nullable String author,
        @Nullable Double rating,
        @Nullable String contents,
        @Nullable String publishedAt,
        @Nullable Integer page,
        @Nullable String language,
        @Nullable String excerpt,
        @Nullable String imageUrl
    ) {
        BookReviewEntity update = bookReviewRepository.update(
            id,
            title,
            author,
            rating,
            contents,
            publishedAt,
            page,
            language,
            excerpt,
            imageUrl
        );

        return UpdateReviewRespDto.of(update);
    }

    @Transactional
    public void likeReview(Long reviewId) {
        bookReviewLikeRepository.findByBookReviewId(reviewId)
            .ifPresent(it -> bookReviewLikeRepository.incrementLikes(it.bookReviewId()));
    }
}
