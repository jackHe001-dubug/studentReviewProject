package com.learning.platform.controller;

import com.learning.platform.common.BusinessException;
import com.learning.platform.common.Result;
import com.learning.platform.dto.PageResult;
import com.learning.platform.dto.UpdateUserStatusRequest;
import com.learning.platform.dto.UserProfileResponse;
import com.learning.platform.enums.UserRole;
import com.learning.platform.security.AuthContext;
import com.learning.platform.security.AuthUser;
import com.learning.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<PageResult<UserProfileResponse>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        return Result.ok(userService.listUsers(page, size));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateUserStatusRequest request) {
        AuthUser operator = requireAdmin();
        userService.updateStatus(id, request.getStatus(), operator);
        return Result.ok();
    }

    private AuthUser requireAdmin() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null || authUser.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权限");
        }
        return authUser;
    }
}
