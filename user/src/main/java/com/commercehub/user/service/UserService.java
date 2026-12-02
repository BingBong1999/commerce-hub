package com.commercehub.user.service;

import com.commercehub.user.domain.User;
import com.commercehub.user.domain.UserAddress;
import com.commercehub.user.dto.request.UserAddressRequest;
import com.commercehub.user.dto.request.UserCreateRequest;
import com.commercehub.user.dto.response.UserAddressResponse;
import com.commercehub.user.dto.response.UserResponse;
import com.commercehub.user.repository.UserAddressRepository;
import com.commercehub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository userAddressRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        User user = User.builder()
                .id(request.getId())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .phone(request.getPhone())
                .build();

        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        return UserResponse.from(user);
    }

    public UserAddressResponse createAddress(Long userId, UserAddressRequest request) {
        UserAddress address = UserAddress.builder()
                .userId(userId)
                .alias(request.getAlias())
                .recipient(request.getRecipient())
                .phone(request.getPhone())
                .zipcode(request.getZipcode())
                .address1(request.getAddress1())
                .address2(request.getAddress2())
                .isDefault(request.getIsDefault())
                .build();
        return UserAddressResponse.from(userAddressRepository.save(address));
    }

    public List<UserAddressResponse> getAddresses(Long userId) {
        return userAddressRepository.findByUserId(userId)
                .stream()
                .map(UserAddressResponse::from)
                .toList();
    }
}
