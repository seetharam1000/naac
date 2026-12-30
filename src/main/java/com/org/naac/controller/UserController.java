package com.org.naac.controller;

import com.org.naac.dto.UserPayload;
import com.org.naac.service.UserService;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

@Controller
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @MutationMapping
    public UserPayload login(@Argument String enrollId, @Argument String password) {
        return userService.loginCheck(enrollId, password);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserPayload createUser(@Argument @Valid UserPayload input) {
        return userService.registerUser(input);
    }
}