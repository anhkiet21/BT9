package com.example.demo.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.service.CategoryService;

@Controller
public class CategoryGraphQLController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryGraphQLController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryService.getAllCategories();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.getCategoryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
    }

    @MutationMapping
    public Category createCategory(@Argument String name, @Argument String description) {
        Category c = new Category(name, description);
        return categoryService.createCategory(c);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument String name, @Argument String description) {
        Category updated = new Category();
        updated.setName(name);
        updated.setDescription(description);
        return categoryService.updateCategory(id, updated);
    }

    @MutationMapping
    public boolean deleteCategory(@Argument Long id) {
        categoryService.deleteCategory(id);
        return true;
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public Set<Product> products(Category category) {
        return categoryService.getProductsOfCategory(category.getId());
    }
}
