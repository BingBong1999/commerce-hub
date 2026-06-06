package com.commercehub.user.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UserAddressRequest {

    private String alias;
    private String recipient;
    private String phone;
    private String zipcode;
    private String address1;
    private String address2;
    private Boolean isDefault;
}