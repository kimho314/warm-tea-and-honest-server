package com.luna.warmteaandhonestreviews.repository;

import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.luna.warmteaandhonestreviews.TestcontainersConfig;
import com.luna.warmteaandhonestreviews.config.JdbcDBConfig;
import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import com.luna.warmteaandhonestreviews.dto.GetCategoriesByIdsDto;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JdbcDBConfig.class, TestcontainersConfig.class})
//@Import({JdbcDBConfig.class})
@DataJdbcTest
public class CategoryRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(CategoryRepositoryTest.class);

    @Autowired
    CategoryRepository categoryRepository;

    @Test
    @Transactional
    void saveCategoryTest() {
        //given
        CategoryEntity categoryEntity = new CategoryEntity("SyFi");

        //when
        CategoryEntity saved = categoryRepository.save(categoryEntity);

        //then
        assertThat(saved.id()).isNotNull();
        assertThat(saved.name()).isEqualTo("SyFi");
    }

    @Test
    @Transactional
    void findAllCategoriesByIds() {
        //given
        List<Long> ids = List.of(31L, 32L);

        //when
        List<GetCategoriesByIdsDto> categories = categoryRepository.findAllCategoriesByIds(
            ids);

        //then
        assertThat(categories).isNotNull();
        Map<Long, List<String>> collect = categories.stream()
            .collect(Collectors.groupingBy(GetCategoriesByIdsDto::reviewId,
                mapping(GetCategoriesByIdsDto::name, toList())));
        log.info("categories: {}", collect);
    }
}
