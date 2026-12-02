package com.commercehub.user.dto.response;

import com.commercehub.user.domain.User;
import com.commercehub.user.domain.UserStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private String id;
    private String email;
    private String name;
    private String phone;
    private UserStatus status;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .status(user.getStatus())
                .build();
    }
}