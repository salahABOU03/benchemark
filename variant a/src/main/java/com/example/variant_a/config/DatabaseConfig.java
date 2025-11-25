package com.example.variant_a.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConfig {

    private static EntityManagerFactory emf;

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            Map<String, Object> properties = new HashMap<>();
            properties.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
            properties.put("jakarta.persistence.jdbc.url", System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://postgres:5432/benchmark"));
            properties.put("jakarta.persistence.jdbc.user", System.getenv().getOrDefault("DB_USER", "user"));
            properties.put("jakarta.persistence.jdbc.password", System.getenv().getOrDefault("DB_PASSWORD", "password"));
            properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            properties.put("hibernate.hbm2ddl.auto", "validate");
            properties.put("hibernate.show_sql", "false");
            properties.put("hibernate.format_sql", "false");
            properties.put("hibernate.cache.use_second_level_cache", "false");
            properties.put("hibernate.cache.use_query_cache", "false");

            // HikariCP configuration
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl((String) properties.get("jakarta.persistence.jdbc.url"));
            hikariConfig.setUsername((String) properties.get("jakarta.persistence.jdbc.user"));
            hikariConfig.setPassword((String) properties.get("jakarta.persistence.jdbc.password"));
            hikariConfig.setMaximumPoolSize(20);
            hikariConfig.setMinimumIdle(10);
            hikariConfig.setConnectionTimeout(30000);
            hikariConfig.setIdleTimeout(600000);
            hikariConfig.setMaxLifetime(1800000);

            HikariDataSource dataSource = new HikariDataSource(hikariConfig);
            properties.put("jakarta.persistence.nonJtaDataSource", dataSource);

            emf = Persistence.createEntityManagerFactory("variant-a", properties);
        }
        return emf;
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
