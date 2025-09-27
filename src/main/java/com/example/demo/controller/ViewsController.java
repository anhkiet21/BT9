package com.example.demo.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;

@Controller
public class ViewsController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final UserService userService;

    @Autowired
    public ViewsController(ProductService productService,
            CategoryService categoryService,
            UserService userService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    // Home -> show products sorted by price
    @GetMapping({"/", "/index"})
    public String index(Model model) {
        List<Product> products = productService.getAllProductsSortedByPrice();
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "index";
    }

    // Products list (optionally filter by category)
    @GetMapping("/products")
    public String products(@RequestParam(value = "categoryId", required = false) Long categoryId, Model model) {
        if (categoryId != null) {
            Set<Product> products = productService.getProductsByCategoryId(categoryId);
            model.addAttribute("products", products);
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product/products";
    }

    // Product detail / edit form
    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product p = productService.getProductById(id).orElse(null);
        model.addAttribute("product", p);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("users", userService.getAllUsers());
        return "admin/product/product";
    }

    // Create product form page (empty form)
    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("users", userService.getAllUsers());
        return "admin/product/product_form";
    }

    // Categories list
    @GetMapping("/categories")
    public String categories(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        return "admin/category/categories";
    }

    // Category detail (products in category)
    @GetMapping("/categories/{id}")
    public String categoryDetail(@PathVariable Long id, Model model) {
        Category c = categoryService.getCategoryById(id).orElse(null);
        model.addAttribute("category", c);
        model.addAttribute("products", c != null ? c.getProducts() : null);
        return "admin/category/category";
    }

    // Create category form (empty)
    @GetMapping("/categories/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category/category_form";
    }

    // Edit category form
    @GetMapping("/categories/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        Category c = categoryService.getCategoryById(id).orElse(null);
        model.addAttribute("category", c);
        return "admin/category/category_form";
    }

    // Users list
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "users";
    }

    // Register form
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // Handle register submit (post)
    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute User user, RedirectAttributes ra) {
        try {
            User saved = userService.register(user);
            ra.addFlashAttribute("success", "Đăng ký thành công: " + saved.getEmail());
            return "redirect:/login";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    // Login view (Spring Security may handle POST)
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
            Model model) {
        if (error != null) {
            model.addAttribute("error", "Login failed");
        }
        return "login";
    }
}
