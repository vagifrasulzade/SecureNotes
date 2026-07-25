package com.securenotes.service;

import com.securenotes.config.AppProperties;
import com.securenotes.dto.auth.AuthResponse;
import com.securenotes.dto.auth.LoginRequest;
import com.securenotes.dto.auth.RegisterRequest;
import com.securenotes.entity.User;
import com.securenotes.exception.ConflictException;
import com.securenotes.mapper.UserMapper;
import com.securenotes.repository.UserRepository;
import com.securenotes.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AppProperties props;
    private final UserMapper mapper;


    @Transactional
    public AuthResponse register(RegisterRequest req) {

        if (users.existsByUsername(req.username())) {
            throw new ConflictException("username already taken");
        }

        if (users.existsByEmail(req.email())) {
            throw new ConflictException("email already taken");
        }

        String passwordHash = encoder.encode(req.password());

        User user = mapper.toEntity(req, passwordHash);

        users.save(user);

        return issue(user);
    }


    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        User user = users.findByUsername(req.username())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid credentials")
                );

        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return issue(user);
    }


    private AuthResponse issue(User user) {

        String token = jwt.issueAccessToken(
                user.getId(),
                user.getUsername()
        );

        return new AuthResponse(
                "Bearer",
                token,
                props.getSecurity()
                        .getJwt()
                        .getAccessTokenTtlSeconds(),
                user.getId(),
                user.getUsername()
        );
    }
}