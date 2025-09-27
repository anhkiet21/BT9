package com.example.demo.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register: create new user with encoded password
    public User register(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email must not be null or empty");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // set default empty sets để tránh lỗi lazy loading / null
        if (user.getProducts() == null) {
            user.setProducts(new HashSet<>());
        }
        if (user.getCategories() == null) {
            user.setCategories(new HashSet<>());
        }

        return userRepository.save(user);
    }

    // Login: return user if email/password match
    @Transactional(readOnly = true)
    public Optional<User> login(String email, String rawPassword) {
        return userRepository.findByEmail(email)
                .filter(u -> rawPassword != null && passwordEncoder.matches(rawPassword, u.getPassword()));
    }

    // Create user (alias to register)
    public User createUser(User user) {
        return register(user);
    }

    // Read
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Update user fields; will encode password if provided
    public User updateUser(Long id, User updated) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + id));

        if (updated.getFullname() != null) {
            existing.setFullname(updated.getFullname());
        }

        if (updated.getEmail() != null && !updated.getEmail().equals(existing.getEmail())) {
            if (userRepository.existsByEmail(updated.getEmail())) {
                throw new IllegalArgumentException("Email already in use");
            }
            existing.setEmail(updated.getEmail());
        }

        if (updated.getPassword() != null && !updated.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(updated.getPassword()));
        }

        if (updated.getPhone() != null) {
            existing.setPhone(updated.getPhone());
        }

        // keep associations if provided (caller may set categories/products on DTO before calling)
        if (updated.getCategories() != null) {
            existing.setCategories(updated.getCategories());
        }
        if (updated.getProducts() != null) {
            existing.setProducts(updated.getProducts());
        }

        return userRepository.save(existing);
    }

    // Delete
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
