package com.learning.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.platform.common.BusinessException;
import com.learning.platform.dto.LoginRequest;
import com.learning.platform.dto.LoginResponse;
import com.learning.platform.dto.PageResult;
import com.learning.platform.dto.RegisterRequest;
import com.learning.platform.dto.UserProfileResponse;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.enums.UserStatus;
import com.learning.platform.mapper.UserMapper;
import com.learning.platform.security.AuthUser;
import com.learning.platform.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.STUDENT);
        user.setStatus(UserStatus.ENABLED);
        userMapper.insert(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != UserStatus.ENABLED) {
            throw new BusinessException(403, "账号已禁用");
        }
        String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toProfile(user));
    }

    public UserProfileResponse currentUser(AuthUser authUser) {
        User user = userMapper.selectById(authUser.getUserId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return toProfile(user);
    }

    public PageResult<UserProfileResponse> listUsers(long page, long size) {
        Page<User> userPage = userMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreatedAt)
        );
        List<UserProfileResponse> records = userPage.getRecords().stream()
                .map(this::toProfile)
                .collect(Collectors.toList());
        return new PageResult<>(userPage.getTotal(), page, size, records);
    }

    @Transactional
    public void updateStatus(Long targetUserId, UserStatus status, AuthUser operator) {
        if (operator.getUserId().equals(targetUserId) && status == UserStatus.DISABLED) {
            throw new BusinessException("不能禁用自己的账号");
        }
        User user = userMapper.selectById(targetUserId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public User findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public void createAdminIfAbsent(String username, String rawPassword) {
        User existing = findByUsername(username);
        if (existing != null) {
            return;
        }
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ENABLED);
        userMapper.insert(admin);
    }

    private UserProfileResponse toProfile(User user) {
        UserProfileResponse profile = new UserProfileResponse();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setRole(user.getRole());
        profile.setStatus(user.getStatus());
        profile.setCreatedAt(user.getCreatedAt());
        return profile;
    }
}
