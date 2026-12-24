package com.luna.warmteaandhonestreviews.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessRequest;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessResponse;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.prettyPrint;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.luna.warmteaandhonestreviews.dto.GetReviewsRespDto;
import com.luna.warmteaandhonestreviews.dto.ReviewDto;
import com.luna.warmteaandhonestreviews.service.CategoryService;
import com.luna.warmteaandhonestreviews.service.ReviewService;
import com.luna.warmteaandhonestreviews.service.UserService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.WebApplicationContext;

@ExtendWith(RestDocumentationExtension.class)
@WebMvcTest(ApiReviewController.class)
public class ApiReviewControllerTest {

    private MockMvc mockMvc;

    @MockitoBean
    ReviewService reviewService;
    @MockitoBean
    UserService userService;
    @MockitoBean
    CategoryService categoryService;

    @BeforeEach
    void setUp(WebApplicationContext webApplicationContext,
        RestDocumentationContextProvider restDocumentation) {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
            .apply(documentationConfiguration(restDocumentation))
            .alwaysDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint())))
            .build();
    }

    @Test
    void getApiReviewTest() throws Exception {
        //given
        Long testId = 1L;
        Long adminUserId = 1L;
        String title = "test title";
        String slug = "test-title";
        String author = "test author";
        double rating = 4.5;
        int page = 300;
        String language = "English";
        List<String> categories = List.of("Fiction");
        LocalDate publishedAt = LocalDate.now();
        LocalDate createdAt = LocalDate.now();
        String coverImage = "test cover image";
        String excerpt = "test excerpt";
        String content = "<html><h1>Hello</html>";
        String image = "test image";

        Mockito.when(reviewService.getReview(testId))
            .thenReturn(new ReviewDto(
                testId,
                adminUserId,
                title,
                slug,
                author,
                rating,
                page,
                language,
                categories,
                publishedAt,
                createdAt,
                coverImage,
                excerpt,
                content,
                image
            ));

        // when
        ResultActions perform = mockMvc.perform(
            get("/api/reviews/{id}", testId)
                .contentType(MediaType.APPLICATION_JSON));

        // then
        perform
            .andExpect(status().isOk())
            .andDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint()),
                pathParameters(
                    parameterWithName("id").description("review id")
                ),
                responseFields(fieldWithPath("id").description("review id"),
                    fieldWithPath("adminUserId").description("review admin user id"),
                    fieldWithPath("title").description("review title"),
                    fieldWithPath("slug").description("review slug"),
                    fieldWithPath("author").description("review author"),
                    fieldWithPath("rating").description("review rating"),
                    fieldWithPath("page").description("review page"),
                    fieldWithPath("language").description("review language"),
                    fieldWithPath("categories").description("review category"),
                    fieldWithPath("publishedAt").description("review published at"),
                    fieldWithPath("createdAt").description("review created at"),
                    fieldWithPath("coverImage").description("review cover image"),
                    fieldWithPath("excerpt").description("review excerpt"),
                    fieldWithPath("imageUrl").description("test url"),
                    fieldWithPath("content").description("review contents"))
            ));
    }

    @Test
    void getApiReviewImageTest() throws Exception {
        //given
        Long id = 1L;
        Long adminUserId = 1L;
        String coverImage = "test cover image";

        List<ReviewDto> reviewDtos = new ArrayList<>();
        String title = "test title";
        String slug = "test-title";
        String author = "test author";
        double rating = 4.5;
        int bookPage = 300;
        String language = "English";
        List<String> categories = List.of("Fiction");
        LocalDate publishedAt = LocalDate.now();
        LocalDate createdAt = LocalDate.now();
        String excerpt = "test excerpt";
        String content = "<html><h1>Hello</html>";
        String url = "http://test.com";

        ReviewDto review1 = new ReviewDto(id,
            adminUserId,
            title,
            slug,
            author,
            rating,
            bookPage,
            language,
            categories,
            publishedAt,
            createdAt,
            coverImage,
            excerpt,
            content,
            url
        );
        reviewDtos.add(review1);

        Mockito.when(reviewService.getReview(anyLong()))
            .thenReturn(review1);

        //when
        ResultActions perform = mockMvc.perform(get("/api/reviews/{id}/image", id)
            .contentType(MediaType.APPLICATION_JSON));

        //then
        perform
            .andExpect(status().isOk())
            .andDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint()),
                pathParameters(
                    parameterWithName("id").description("review id")
                ),
                responseFields(fieldWithPath("imageUrl").description(
                    "https://warm-tea-and-honest.s3.eu-west-2.amazonaws.com/dev/wheelie-awkward-romance.jpg"))
            ));
    }


    @Test
    void getRecentReviewsTest() throws Exception {
        // given
        Long adminUserId = 1L;

        List<ReviewDto> reviewDtos = new ArrayList<>();
        Long id = 1L;
        String title = "test title";
        String slug = "test-title";
        String author = "test author";
        double rating = 4.5;
        int bookPage = 300;
        String language = "English";
        List<String> categories = List.of("Fiction");
        LocalDate publishedAt = LocalDate.now();
        LocalDate createdAt = LocalDate.now();
        String coverImage = "test cover image";
        String excerpt = "test excerpt";
        String content = "<html><h1>Hello</html>";
        String url = "http://test.com";

        ReviewDto review1 = new ReviewDto(id,
            adminUserId,
            title,
            slug,
            author,
            rating,
            bookPage,
            language,
            categories,
            publishedAt,
            createdAt,
            coverImage,
            excerpt,
            content,
            url
        );
        reviewDtos.add(review1);

        String sort = "recent";
        Mockito.when(reviewService.getRecentReviews(sort))
            .thenReturn(reviewDtos);

        // when
        ResultActions perform = mockMvc.perform(
            get("/api/reviews")
                .queryParam("sort", sort)
                .contentType(MediaType.APPLICATION_JSON));

        // then
        perform
            .andExpect(status().isOk())
            .andDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint()),
                queryParameters(
                    parameterWithName("sort").description("sort by recent or popular")
                ),
                responseFields(
                    fieldWithPath("reviews[]").description("An array of reviews"),
                    fieldWithPath("reviews[].id").description("An review's id"),
                    fieldWithPath("reviews[].adminUserId").description("An review's admin user id"),
                    fieldWithPath("reviews[].title").description("An review's title"),
                    fieldWithPath("reviews[].slug").description("An review's slug"),
                    fieldWithPath("reviews[].author").description("An review's author"),
                    fieldWithPath("reviews[].rating").description("An review's rating"),
                    fieldWithPath("reviews[].page").description("An review's book page"),
                    fieldWithPath("reviews[].language").description("An review's language"),
                    fieldWithPath("reviews[].categories").description("An review's category"),
                    fieldWithPath("reviews[].publishedAt").description("An review's published at"),
                    fieldWithPath("reviews[].createdAt").description("An review's created at"),
                    fieldWithPath("reviews[].coverImage").description("An review's cover image"),
                    fieldWithPath("reviews[].excerpt").description("An review's excerpt"),
                    fieldWithPath("reviews[].content").description("review contents"),
                    fieldWithPath("reviews[].imageUrl").description("test url")
                )));
    }

    @Test
    void getReviewsTest() throws Exception {
        // given
        Long adminUserId = 1L;

        List<ReviewDto> reviewDtos = new ArrayList<>();
        Long id = 1L;
        String title = "test title";
        String slug = "test-title";
        String author = "test author";
        double rating = 4.5;
        int bookPage = 300;
        String language = "English";
        List<String> categories = List.of("Fiction");
        LocalDate publishedAt = LocalDate.now();
        LocalDate createdAt = LocalDate.now();
        String coverImage = "test cover image";
        String excerpt = "test excerpt";
        String content = "<html><h1>Hello</html>";
        String url = "http://test.com";

        ReviewDto review1 = new ReviewDto(id,
            adminUserId,
            title,
            slug,
            author,
            rating,
            bookPage,
            language,
            categories,
            publishedAt,
            createdAt,
            coverImage,
            excerpt,
            content,
            url
        );
        reviewDtos.add(review1);

        int page = 0;
        int offset = 6;
        String category = "Fiction";
        GetReviewsRespDto resp = new GetReviewsRespDto(reviewDtos, 1L, 0, 6);
        Mockito.when(reviewService.getReviews(0, 6, category))
            .thenReturn(resp);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("page", String.valueOf(page));
        params.add("offset", String.valueOf(offset));
        params.add("category", category);

        // when
        ResultActions perform = mockMvc.perform(
            get("/api/reviews")
                .params(params)
                .contentType(MediaType.APPLICATION_JSON));

        // then
        perform
            .andExpect(status().isOk())
            .andDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint()),
                queryParameters(
                    parameterWithName("page").description("page number"),
                    parameterWithName("offset").description("number of reviews to skip"),
                    parameterWithName("category").description("category name").optional()
                ),
                responseFields(
                    fieldWithPath("reviews[]").description("An array of reviews"),
                    fieldWithPath("reviews[].id").description("An review's id"),
                    fieldWithPath("reviews[].adminUserId").description("An review's admin user id"),
                    fieldWithPath("reviews[].title").description("An review's title"),
                    fieldWithPath("reviews[].slug").description("An review's slug"),
                    fieldWithPath("reviews[].author").description("An review's author"),
                    fieldWithPath("reviews[].rating").description("An review's rating"),
                    fieldWithPath("reviews[].page").description("An review's book page"),
                    fieldWithPath("reviews[].language").description("An review's language"),
                    fieldWithPath("reviews[].categories").description("An review's category"),
                    fieldWithPath("reviews[].publishedAt").description("An review's published at"),
                    fieldWithPath("reviews[].createdAt").description("An review's created at"),
                    fieldWithPath("reviews[].coverImage").description("An review's cover image"),
                    fieldWithPath("reviews[].excerpt").description("An review's excerpt"),
                    fieldWithPath("reviews[].content").description("review contents"),
                    fieldWithPath("reviews[].imageUrl").description("test url"),
                    fieldWithPath("total").description("total number of reviews"),
                    fieldWithPath("page").description("page number"),
                    fieldWithPath("offset").description("offset number")
                )));
    }

    @Test
    void incrementLikesTest() throws Exception {
        //given
        Long reviewId = 1L;

        Mockito.doNothing().when(reviewService).likeReview(reviewId);

        //when
        ResultActions perform = mockMvc.perform(
            post("/api/reviews/{review-id}/likes", reviewId)
                .contentType(MediaType.APPLICATION_JSON));

        //then
        perform
            .andExpect(status().isOk())
            .andDo(document("{method-name}",
                preprocessRequest(prettyPrint()),
                preprocessResponse(prettyPrint()),
                pathParameters(
                    parameterWithName("review-id").description("review id")
                )));
    }
}
