package com.example.demo.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;

@Controller
public class UserGraphQLController {

    private final UserService userService;

    @Autowired
    public UserGraphQLController(UserService userService) {
        this.userService = userService;
    }

    @QueryMapping
    public List<User> users() {
        return userService.getAllUsers();
    }

    @QueryMapping
    public User userById(@Argument Long id) {
        return userService.getUserById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

    @MutationMapping
    public User register(@Argument String fullname,
            @Argument String email,
            @Argument String password,
            @Argument String phone) {
        User u = new User(fullname, email, password, phone);
        return userService.register(u);
    }

    @MutationMapping
    public User createUser(@Argument("input") java.util.Map<String, Object> input) {
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }
        User u = new User();
        u.setFullname((String) input.get("fullname"));
        u.setEmail((String) input.get("email"));
        u.setPassword((String) input.get("password"));
        u.setPhone((String) input.get("phone"));
        return userService.createUser(u);
    }

    @MutationMapping
    public boolean deleteUser(@Argument Long id) {
        userService.deleteUser(id);
        return true;
    }

    @QueryMapping
    public User login(@Argument String email, @Argument String password) {
        return userService.login(email, password)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    }
}
