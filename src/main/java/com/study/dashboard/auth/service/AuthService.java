package com.study.dashboard.auth.service;

import com.study.dashboard.auth.dto.LoginRequest;
import com.study.dashboard.auth.dto.LoginResponse;
import com.study.dashboard.auth.dto.RegisterRequest;
import com.study.dashboard.auth.jwt.CustomUserDetailsService;
import com.study.dashboard.auth.jwt.JwtUtil;
import com.study.dashboard.common.exception.CustomException;
import com.study.dashboard.domain.user.entity.Role;
import com.study.dashboard.domain.user.entity.User;
import com.study.dashboard.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    // AuthenticationManager가 자격증명을 검증하고 실패 시 예외를 던짐
    // → 인증 로직을 Spring Security에 위임하여 중복 구현 방지
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtUtil.generateToken(userDetails);

        User user = userRepository.findByUsername(request.username()).orElseThrow();
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new CustomException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new CustomException(HttpStatus.CONFLICT, "Email already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        userRepository.save(user);
    }
}
