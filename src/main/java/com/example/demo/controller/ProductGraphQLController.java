package com.example.demo.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.service.ProductService;

@Controller
public class ProductGraphQLController {

    private final ProductService productService;

    @Autowired
    public ProductGraphQLController(ProductService productService) {
        this.productService = productService;
    }

    @QueryMapping
    public List<Product> products() {
        return productService.getAllProducts();
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
    }

    @QueryMapping
    public List<Product> productsSortedByPrice() {
        return productService.getAllProductsSortedByPrice();
    }

    @QueryMapping
    public Set<Product> productsByCategory(@Argument Long categoryId) {
        return productService.getProductsByCategoryId(categoryId);
    }

    @MutationMapping
    public Product createProduct(@Argument String name,
            @Argument Double price,
            @Argument String description,
            @Argument Long userId,
            @Argument List<Long> categoryIds) {

        User u = null;
        if (userId != null) {
            u = new User();
            u.setId(userId);
        }

        Set<Category> cats = new HashSet<>();
        if (categoryIds != null) {
            cats = categoryIds.stream().map(id -> {
                Category c = new Category();
                c.setId(id);
                return c;
            }).collect(Collectors.toSet());
        }

        Product p = new Product(name, price, description, u, cats);
        return productService.createProduct(p);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id,
            @Argument String name,
            @Argument Double price,
            @Argument String description,
            @Argument Long userId,
            @Argument List<Long> categoryIds) {

        Product updated = new Product();
        updated.setName(name);
        updated.setPrice(price);
        updated.setDescription(description);

        if (userId != null) {
            User u = new User();
            u.setId(userId);
            updated.setUser(u);
        }

        if (categoryIds != null) {
            Set<Category> cats = categoryIds.stream().map(cid -> {
                Category c = new Category();
                c.setId(cid);
                return c;
            }).collect(Collectors.toSet());
            updated.setCategories(cats);
        }

        return productService.updateProduct(id, updated);
    }

    @MutationMapping
    public boolean deleteProduct(@Argument Long id) {
        productService.deleteProduct(id);
        return true;
    }

    // optional: resolve user when requested inside Product GraphQL type
    @SchemaMapping(typeName = "Product", field = "user")
    public User resolveUser(Product product) {
        return product.getUser();
    }
}
