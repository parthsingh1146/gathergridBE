package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id , String name , String email , String phoneNo,
        UserRole role , Instant createdAt
        )
{
    public static UserResponse from (User user){
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getPhoneNo(),user.getRole(), user.getCreatedAt());
    }
}
