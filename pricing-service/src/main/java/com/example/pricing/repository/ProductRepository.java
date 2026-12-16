package com.example.pricing.repository;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Repository
public class ProductRepository {
    private final DatabaseClient database;

    public ProductRepository(DatabaseClient database) {
        this.database = database;
    }

    public Mono<BigDecimal> findUnitPrice(String productId) {
        return database.sql("SELECT price FROM products WHERE id = :id")
                .bind("id", productId)
                .mapValue(BigDecimal.class)
                .one();
    }
}
