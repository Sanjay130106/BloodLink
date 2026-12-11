package com.bloodlink.service;

import com.bloodlink.dto.AuthResponse;
import com.bloodlink.dto.LoginRequest;
import com.bloodlink.dto.RegisterRequest;
import com.bloodlink.dto.UserDto;
import com.bloodlink.entity.User;
import com.bloodlink.enums.Role;
import com.bloodlink.repository.UserRepository;
import com.bloodlink.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email address is already in use.");
        }

        // Strict role sanitization: public registrations cannot self-assign ROLE_ADMIN
        Role role = Role.ROLE_DONOR;
        if (request.getRole() != null) {
            String requested = request.getRole().trim().toUpperCase();
            if (requested.contains("RECIPIENT")) {
                role = Role.ROLE_RECIPIENT;
            } else {
                role = Role.ROLE_DONOR;
            }
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getFullName().trim(), email, hashedPassword, role);
        User savedUser = userRepository.save(user);

        String token = tokenProvider.generateTokenForEmail(savedUser.getEmail(), savedUser.getRole().name());
        return new AuthResponse(token, new UserDto(savedUser));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

            String token = tokenProvider.generateToken(authentication);
            return new AuthResponse(token, new UserDto(user));
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
        return new UserDto(user);
    }
}
