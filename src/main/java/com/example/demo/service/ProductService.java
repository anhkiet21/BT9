package com.example.demo.service;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public ProductService(ProductRepository productRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create product — will link existing user/categories when ids provided
    public Product createProduct(Product product) {
        // attach user if id provided
        if (product.getUser() != null && product.getUser().getId() != null) {
            User user = userRepository.findById(product.getUser().getId())
                    .orElseThrow(() -> new NoSuchElementException("User not found with id: " + product.getUser().getId()));
            product.setUser(user);
        }

        // attach categories: if id present use existing, otherwise save new
        if (product.getCategories() != null && !product.getCategories().isEmpty()) {
            Set<Category> attached = new HashSet<>();
            for (Category c : product.getCategories()) {
                if (c.getId() != null) {
                    Category cat = categoryRepository.findById(c.getId())
                            .orElseThrow(() -> new NoSuchElementException("Category not found with id: " + c.getId()));
                    attached.add(cat);
                } else {
                    attached.add(categoryRepository.save(c));
                }
            }
            product.setCategories(attached);
        }

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // All products sorted by price ascending
    @Transactional(readOnly = true)
    public List<Product> getAllProductsSortedByPrice() {
        return productRepository.findAll(Sort.by("price").ascending());
    }

    // Get all products for a category id
    @Transactional(readOnly = true)
    public Set<Product> getProductsByCategoryId(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("Category not found with id: " + categoryId));
        return category.getProducts();
    }

    // Update product; will update associations similarly to create
    public Product updateProduct(Long id, Product updated) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + id));

        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getPrice() != null) {
            existing.setPrice(updated.getPrice());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }

        if (updated.getUser() != null) {
            if (updated.getUser().getId() != null) {
                User user = userRepository.findById(updated.getUser().getId())
                        .orElseThrow(() -> new NoSuchElementException("User not found with id: " + updated.getUser().getId()));
                existing.setUser(user);
            } else {
                existing.setUser(null);
            }
        }

        if (updated.getCategories() != null) {
            Set<Category> attached = new HashSet<>();
            for (Category c : updated.getCategories()) {
                if (c.getId() != null) {
                    Category cat = categoryRepository.findById(c.getId())
                            .orElseThrow(() -> new NoSuchElementException("Category not found with id: " + c.getId()));
                    attached.add(cat);
                } else {
                    attached.add(categoryRepository.save(c));
                }
            }
            existing.setCategories(attached);
        }

        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NoSuchElementException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
}
