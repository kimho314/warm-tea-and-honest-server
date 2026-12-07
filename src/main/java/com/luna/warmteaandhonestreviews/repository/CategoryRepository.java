package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.CategoryEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends ListPagingAndSortingRepository<CategoryEntity, Long>,
    ListCrudRepository<CategoryEntity, Long> {

    @Query(value = "SELECT EXISTS(SELECT 1 FROM categories WHERE name = :name)")
    boolean existsByName(@Param("name") String name);

    @Query(value = "SELECT * FROM categories WHERE name = :name")
    Optional<CategoryEntity> findByName(@Param("name") String name);

    @Query(value = "SELECT * FROM categories WHERE category_id IN (:ids)")
    List<CategoryEntity> findAllByIds(List<Long> ids);
}
