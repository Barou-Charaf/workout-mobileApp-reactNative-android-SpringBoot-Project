package com.example.gymtracker.mapper;

import com.example.gymtracker.dto.AuthDtos.UserDto;
import com.example.gymtracker.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.getCreatedAt());
    }
}
