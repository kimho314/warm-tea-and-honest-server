package com.luna.warmteaandhonestreviews.domain;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(value = "USERS")
public record UserEntity(
    @Id @Column(value = "USER_ID") Long id,
    @Column(value = "USERNAME") String username,
    @Column(value = "PASSWORD") String password,
    @Column(value = "ROLE") String role,
    @CreatedDate @Column(value = "CREATED_AT") LocalDateTime createdAt,
    @LastModifiedDate @Column(value = "UPDATED_AT") LocalDateTime updatedAt
) {

    public UserEntity(String username, String password, String role) {
        this(null, username, password, role, null, null);
    }
}
