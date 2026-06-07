package com.commercehub.order.controller;

import com.commercehub.order.dto.request.OrderCreateRequest;
import com.commercehub.order.dto.response.OrderItemResponse;
import com.commercehub.order.dto.response.OrderResponse;
import com.commercehub.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public OrderResponse createOrder( @RequestBody OrderCreateRequest request ) {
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