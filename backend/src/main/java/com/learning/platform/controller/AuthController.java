package com.learning.platform.controller;

import com.learning.platform.common.Result;
import com.learning.platform.dto.LoginRequest;
import com.learning.platform.dto.LoginResponse;
import com.learning.platform.dto.RegisterRequest;
import com.learning.platform.dto.UserProfileResponse;
import com.learning.platform.security.AuthContext;
import com.learning.platform.security.AuthUser;
import com.learning.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    @GetMapping("/me")
    public Result<UserProfileResponse> me() {
        AuthUser authUser = AuthContext.get();
        return Result.ok(userService.currentUser(authUser));
    }
}
