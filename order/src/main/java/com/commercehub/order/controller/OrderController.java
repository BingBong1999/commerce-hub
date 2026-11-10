package com.commercehub.order.controller;

import com.commercehub.order.dto.request.OrderCreateRequest;
import com.commercehub.order.dto.response.OrderItemResponse;
import com.commercehub.order.dto.response.OrderResponse;
import com.commercehub.order.service.AdmissionTokenValidator;
import com.commercehub.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AdmissionTokenValidator admissionTokenValidator;

    @PostMapping("/orders")
    public OrderResponse createOrder(
            @RequestHeader("X-Admission-Token") String admissionToken,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody OrderCreateRequest request) {

        String userId = jwt.getSubject();

        if (!admissionTokenValidator.validate(admissionToken, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "유효하지 않은 입장권입니다.");
        }

        return orderService.processOrder(request);
    }

    @GetMapping("/orders/{orderId}")
    public OrderResponse getOrder( @PathVariable Long orderId ) {
        return orderService.getOrder(orderId);
    }


    @GetMapping("/orders/{orderId}/items")
    public List<OrderItemResponse> getOrderItems( @PathVariable Long orderId ) {
        return orderService.getOrderItems(orderId);
    }
}