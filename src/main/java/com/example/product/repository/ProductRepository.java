package com.example.product.repository;

import java.util.List;
import java.util.Optional;

import com.example.product.Product;

public class ProductRepository {

    private final List<Product> products = List.of(
            Product.newBuilder()
                    .setProductId(1)
                    .setName("MacBook Air")
                    .setDescription("Apple laptop")
                    .setPrice(1200.0)
                    .setAvailable(true)
                    .setCategory("Electronics")
                    .setRating(4.8f)
                    .build(),

            Product.newBuilder()
                    .setProductId(2)
                    .setName("Clean Code")
                    .setDescription("Programming book")
                    .setPrice(35.0)
                    .setAvailable(false)
                    .setCategory("Books")
                    .setRating(4.7f)
                    .build(),

            Product.newBuilder()
                    .setProductId(3)
                    .setName("iPhone")
                    .setDescription("Apple phone")
                    .setPrice(900.0)
                    .setAvailable(true)
                    .setCategory("Electronics")
                    .setRating(4.6f)
                    .build(),

            Product.newBuilder()
                    .setProductId(4)
                    .setName("Coffee Machine")
                    .setDescription("Coffee machine")
                    .setPrice(150.0)
                    .setAvailable(true)
                    .setCategory("Home")
                    .setRating(4.3f)
                    .build(),

            Product.newBuilder()
                    .setProductId(5)
                    .setName("USB Cable")
                    .setDescription("USB cable")
                    .setPrice(10.0)
                    .setAvailable(false)
                    .setCategory("Accessories")
                    .setRating(4.1f)
                    .build(),

            Product.newBuilder()
                    .setProductId(6)
                    .setName("Java Programming")
                    .setDescription("Home")
                    .setPrice(45.0)
                    .setAvailable(true)
                    .setCategory("Books")
                    .setRating(4.5f)
                    .build(),

            Product.newBuilder()
                    .setProductId(7)
                    .setName("Desk Lamp")
                    .setDescription("Desk lamp")
                    .setPrice(30.0)
                    .setAvailable(true)
                    .setCategory("Home")
                    .setRating(4.2f)
                    .build()
    );

    public Optional<Product> findById(int productId) {
        return products.stream()
                .filter(p -> p.getProductId() == productId)
                .findFirst();
    }

    public List<Product> findAll() {
        return products;
    }

    public List<Product> findAvailable() {
        return products.stream()
                .filter(p -> p.getAvailable())
                .toList();
    }
}
