package com.learning.platform.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.common.Result;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.enums.UserStatus;
import com.learning.platform.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final List<String> WHITE_LIST = List.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthFilter(JwtService jwtService, UserMapper userMapper, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            return true;
        }
        return WHITE_LIST.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                writeUnauthorized(response, "未登录或 Token 缺失");
                return;
            }
            String token = header.substring(7);
            Claims claims;
            try {
                claims = jwtService.parseClaims(token);
            } catch (Exception ex) {
                writeUnauthorized(response, "Token 无效或已过期");
                return;
            }

            Long userId = claims.get("userId", Long.class);
            if (userId == null) {
                userId = Long.valueOf(claims.getSubject());
            }
            User user = userMapper.selectById(userId);
            if (user == null) {
                writeUnauthorized(response, "用户不存在");
                return;
            }
            if (user.getStatus() != UserStatus.ENABLED) {
                writeUnauthorized(response, "账号已禁用");
                return;
            }

            UserRole role = user.getRole();
            AuthContext.set(new AuthUser(user.getId(), user.getUsername(), role));
            filterChain.doFilter(request, response);
        } finally {
            AuthContext.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.fail(401, message));
    }
}
