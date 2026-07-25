package com.securenotes.mapper;

import com.securenotes.dto.auth.RegisterRequest;
import com.securenotes.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(RegisterRequest req,String passwordHash){
        return User.builder()
                .username(req.username())
                .email(req.email())
                .passwordHash(passwordHash)
                .build();
    }
}
