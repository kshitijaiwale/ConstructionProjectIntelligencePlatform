package com.auth.app.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.auth.app.dto.AuthResponse;
import com.auth.app.dto.LoginRequest;
import com.auth.app.dto.RegisterRequest;
import com.auth.app.exception.EmailAlreadyExistsException;
import com.auth.app.exception.InvalidCredentialsException;
import com.auth.app.model.User;
import com.auth.app.repository.UserRepository;
import com.auth.app.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("email already exists");
        }

        String password = passwordEncoder.encode(request.getPassword());
        User user = User.builder().email(request.getEmail())
                .password(password)
                .build();
        user = userRepository.save(user);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccessToken(jwtUtil.generateAccessToken(user));
        authResponse.setRefreshToken(jwtUtil.generateRefreshToken(user));

        return authResponse;

    }

    public AuthResponse loginUser(LoginRequest request) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(request.getEmail(),
                request.getPassword());

        authentication = (UsernamePasswordAuthenticationToken)authenticationManager.authenticate(authentication);

        if (authentication.isAuthenticated()){
            User user = userRepository.findByEmail(request.getEmail()).get();
            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = jwtUtil.generateRefreshToken(user);
            AuthResponse authResponse = new AuthResponse(accessToken, refreshToken);
            return authResponse;
        }
        else{
            throw new InvalidCredentialsException("USERNAME OR PASSWORD IS INVALID");
        }

    }

}
