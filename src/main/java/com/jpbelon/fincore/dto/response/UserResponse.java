package com.jpbelon.fincore.dto.response;

import com.jpbelon.fincore.domain.Role;
import com.jpbelon.fincore.domain.User;

public record UserResponse(
        Long id,
        String email,
        Role role
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}