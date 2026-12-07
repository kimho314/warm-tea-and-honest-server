package com.luna.warmteaandhonestreviews.repository;


import static org.assertj.core.api.Assertions.assertThat;

import com.luna.warmteaandhonestreviews.TestcontainersConfig;
import com.luna.warmteaandhonestreviews.auth.RoleEnum;
import com.luna.warmteaandhonestreviews.config.JdbcDBConfig;
import com.luna.warmteaandhonestreviews.domain.UserEntity;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import({JdbcDBConfig.class, TestcontainersConfig.class})
@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(UserRepositoryTest.class);
    @Autowired
    UserRepository userRepository;

    @Test
    @Transactional
    void saveTest() {
        // given
        UserEntity userEntity = new UserEntity("hoseopi", "1234", RoleEnum.ADMIN.name());

        // when
        UserEntity saved = userRepository.save(userEntity);

        // then
        assertThat(saved).isNotNull();
        log.info("saved={}", saved);
        assertThat(saved.username()).isEqualTo("hoseopi");
        assertThat(saved.password()).isEqualTo("1234");
    }
}
