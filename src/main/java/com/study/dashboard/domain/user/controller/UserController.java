package com.study.dashboard.domain.user.controller;

import com.study.dashboard.common.response.ApiResponse;
import com.study.dashboard.domain.user.dto.UserResponseDto;
import com.study.dashboard.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/api/users/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> getMe(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(userService.getMe(authentication.getName())));
    }

    // SecurityConfig에서 /api/admin/** 에 hasRole("ADMIN") 적용됨
    @GetMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    @DeleteMapping("/api/admin/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}
