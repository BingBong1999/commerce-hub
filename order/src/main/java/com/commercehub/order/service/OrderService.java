package com.commercehub.order.service;

import com.commercehub.order.client.InventoryClient;
import com.commercehub.order.domain.Order;
import com.commercehub.order.domain.OrderItem;
import com.commercehub.order.dto.request.OrderCreateRequest;
import com.commercehub.order.dto.request.OrderItemCreateRequest;
import com.commercehub.order.dto.response.OrderItemResponse;
import com.commercehub.order.dto.response.OrderResponse;
import com.commercehub.order.repository.OrderItemRepository;
import com.commercehub.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryClient inventoryClient;

    public OrderResponse createOrder(OrderCreateRequest request) {
        Order order = Order.builder()
                .userId(request.getUserId())
                .orderNo(request.getOrderNo())
                .totalPrice(request.getTotalPrice())
                .discountPrice(request.getDiscountPrice())
                .finalPrice(request.getFinalPrice())
                .receiverName(request.getReceiverName())
                .receiverPhone(request.getReceiverPhone())
                .zipcode(request.getZipcode())
                .address1(request.getAddress1())
                .address2(request.getAddress2())
                .memo(request.getMemo())
                .build();

        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        return OrderResponse.from(order);
    }

    public OrderItemResponse createOrderItem(Long orderId, OrderItemCreateRequest request) {

        boolean checkStock = inventoryClient.checkStock(
                request.getProductId(),
                request.getProductOptionId(),
                request.getQuantity()
        );


        if ( !checkStock ) {
            throw new IllegalArgumentException("재고가 부족합니다.");
        }

        OrderItem item = OrderItem.builder()
                .orderId(orderId)
                .productId(request.getProductId())
                .productOptionId(request.getProductOptionId())
                .productName(request.getProductName())
                .optionName(request.getOptionName())
                .unitPrice(request.getUnitPrice())
                .quantity(request.getQuantity())
                .itemPrice(request.getItemPrice())
                .build();

        return OrderItemResponse.from(orderItemRepository.save(item));
    }

    public List<OrderItemResponse> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId)
                .stream()
                .map(OrderItemResponse::from)
                .toList();
    }
}