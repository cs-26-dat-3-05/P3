package com.place2book.internal.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Connection to the Place2Book mock database 
 * Inject with {@code @Qualifier("place2book")}
 * Spring creates the connection to our own database automatically
 */
@Configuration(proxyBeanMethods = false)
public class Place2BookDataSourceConfig {
    /**
     * Reads settings from {@code place2book.datasource} in application.yml
     */
    @Qualifier("place2book")
    @Bean(defaultCandidate = false)
    @ConfigurationProperties("place2book.datasource")
    public DataSource place2bookDataSource() {
        return DataSourceBuilder.create().build();
    }
    
    /**
     * Client for running SQL against the mock database, since we dont use Spring Data JPA
     */
    @Bean(defaultCandidate = false)
    @Qualifier("place2book")
    JdbcClient place2bookJdbcClient(@Qualifier("place2book") DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }
}
