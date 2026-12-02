package com.luna.warmteaandhonestreviews.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.repository.config.EnableJdbcAuditing;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@EnableJdbcAuditing
@EnableJdbcRepositories(basePackages = "com.luna.warmteaandhonestreviews.repository")
@Configuration
public class JdbcDBConfig {

}
