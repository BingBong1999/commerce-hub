package com.commercehub.user.controller;

import com.commercehub.user.dto.request.UserAddressRequest;
import com.commercehub.user.dto.request.UserCreateRequest;
import com.commercehub.user.dto.response.UserAddressResponse;
import com.commercehub.user.dto.response.UserResponse;
import com.commercehub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public UserResponse createUser(@RequestBody UserCreateRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }

    @PostMapping("/{userId}/addresses")
    public UserAddressResponse createAddress(
            @PathVariable Long userId,
            @RequestBody UserAddressRequest request
    ) {
        return userService.createAddress(userId, request);
    }

    @GetMapping("/{userId}/addresses")
    public List<UserAddressResponse> getAddresses(@PathVariable Long userId) {
        return userService.getAddresses(userId);
    }
}
