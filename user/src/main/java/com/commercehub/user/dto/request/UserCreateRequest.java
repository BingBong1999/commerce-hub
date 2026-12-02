package com.commercehub.user.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UserCreateRequest {

    private String id;
    private String email;
    private String password;
    private String name;
    private String phone;
}
