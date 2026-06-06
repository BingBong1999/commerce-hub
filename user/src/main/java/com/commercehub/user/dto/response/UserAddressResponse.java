package com.commercehub.user.dto.response;

import com.commercehub.user.domain.UserAddress;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserAddressResponse {

    private Long id;
    private Long userId;
    private String alias;
    private String recipient;
    private String phone;
    private String zipcode;
    private String address1;
    private String address2;
    private Boolean isDefault;

    public static UserAddressResponse from(UserAddress userAddress) {
        return UserAddressResponse.builder()
                .id(userAddress.getId())
                .userId(userAddress.getUserId())
                .alias(userAddress.getAlias())
                .recipient(userAddress.getRecipient())
                .phone(userAddress.getPhone())
                .zipcode(userAddress.getZipcode())
                .address1(userAddress.getAddress1())
                .address2(userAddress.getAddress2())
                .isDefault(userAddress.getIsDefault())
                .build();
    }
}