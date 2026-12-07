package com.luna.warmteaandhonestreviews.repository;

import com.luna.warmteaandhonestreviews.domain.UserEntity;
import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends ListPagingAndSortingRepository<UserEntity, Long>,
    ListCrudRepository<UserEntity, Long> {

    @Query(value = "SELECT * FROM users WHERE username = :username")
    Optional<UserEntity> findByUsername(@Param("username") String username);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
    boolean existsByUsername(@Param("username") String username);
}
