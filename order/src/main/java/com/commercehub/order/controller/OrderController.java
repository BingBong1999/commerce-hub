package com.commercehub.order.controller;

import com.commercehub.order.dto.request.OrderCreateRequest;
import com.commercehub.order.dto.request.OrderItemCreateRequest;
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
        return orderService.createOrder(request);
    }

    @GetMapping("/orders/{orderId}")
    public OrderResponse getOrder( @PathVariable Long orderId ) {
        return orderService.getOrder(orderId);
    }

    @PostMapping("/orders/{orderId}/items")
    public OrderItemResponse createOrderItem( @PathVariable Long orderId, @RequestBody OrderItemCreateRequest request ) {
        return orderService.createOrderItem(orderId, request);
    }

    @GetMapping("/orders/{orderId}/items")
    public List<OrderItemResponse> getOrderItems( @PathVariable Long orderId ) {
        return orderService.getOrderItems(orderId);
    }
}