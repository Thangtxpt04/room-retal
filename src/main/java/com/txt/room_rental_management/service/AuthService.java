package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.LoginRequest;
import com.txt.room_rental_management.dto.request.RegisterRequest;
import com.txt.room_rental_management.dto.response.JwtResponse;
import com.txt.room_rental_management.entity.User;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.UserMapper;
import com.txt.room_rental_management.repository.UserRepository;
import com.txt.room_rental_management.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @Transactional
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        User userPrincipal = (User) authentication.getPrincipal();
        String jwt = jwtUtils.generateToken(userPrincipal);
        String refreshToken = jwtUtils.generateRefreshToken(userPrincipal);

        //Update last login
        userPrincipal.setLastLogin(LocalDateTime.now());
        userRepository.save(userPrincipal);

        return JwtResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken)
                .id(userPrincipal.getId())
                .username(userPrincipal.getUsername())
                .fullName(userPrincipal.getFullName())
                .email(userPrincipal.getEmail())
                .role(userPrincipal.getRole().name())
                .build();
    }

    @Transactional
    public void registerUser(RegisterRequest registerRequest) {
        if(userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("Username da ton tai");
        }

        if(registerRequest.getEmail() != null && userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email da ton tai");
        }

        User user = userMapper.toEntity(registerRequest);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(User.Role.STAFF);

        // Đảm bảo các trường bắt buộc được set
        if (user.getPermissions() == null) {
            user.setPermissions("[]");
        }
        if (user.getIsActive() == null) {
            user.setIsActive(true);
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }
        if (user.getUpdatedAt() == null) {
            user.setUpdatedAt(LocalDateTime.now());
        }

        log.info("User before save: fullName={}, isActive={}, permissions={}",
                user.getFullName(), user.getIsActive(), user.getPermissions());

        userRepository.save(user);
        log.info("register user success: {}", registerRequest.getUsername());
    }

    public JwtResponse refreshToken(String refreshToken) {
        if(!jwtUtils.validateJwtToken(refreshToken)) {
            throw new BadRequestException("Refresh token khong hop le");
        }

        String username = jwtUtils.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if(!user.getIsActive()) {
            throw new BadRequestException("Tai khoan bi vo hieu hoa");
        }

        String newToken = jwtUtils.generateToken(user);
        String newRefreshToken = jwtUtils.generateRefreshToken(user);

        return JwtResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
