package com.commercehub.order.service;

import com.commercehub.order.client.InventoryClient;
import com.commercehub.order.domain.Order;
import com.commercehub.order.domain.OrderItem;
import com.commercehub.order.dto.request.InventoryReserveRequest;
import com.commercehub.order.dto.request.OrderCreateRequest;
import com.commercehub.order.dto.request.OrderItemCreateRequest;
import com.commercehub.order.dto.response.OrderItemResponse;
import com.commercehub.order.dto.response.OrderResponse;
import com.commercehub.order.exception.BusinessException;
import com.commercehub.order.exception.ErrorCode;
import com.commercehub.order.repository.OrderItemRepository;
import com.commercehub.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryClient inventoryClient;

    public OrderResponse processOrder(OrderCreateRequest request) {

        if ( !reserve(request.getItems()) ) {
            throw new BusinessException(ErrorCode.RESERVE_FAILED);
        }

        /* 주문 생성 */
        Order order = Order.builder()
                .userId(request.getUserId())
                .orderNo("ORD-" + UUID.randomUUID())
                .totalPrice(request.getTotalPrice())
                .discountPrice(request.getDiscountPrice() == null ? BigDecimal.ZERO : request.getDiscountPrice())
                .finalPrice(request.getFinalPrice())
                .receiverName(request.getReceiverName())
                .receiverPhone(request.getReceiverPhone())
                .zipcode(request.getZipcode())
                .address1(request.getAddress1())
                .address2(request.getAddress2())
                .memo(request.getMemo())
                .build();

        Order savedOrder = orderRepository.save(order);

        /* 주문 아이템 생성 */

        for ( OrderItemCreateRequest requestItem : request.getItems() ) {

            OrderItem item = OrderItem.builder()
                    .orderId(savedOrder.getId())
                    .productId(requestItem.getProductId())
                    .productOptionId(requestItem.getProductOptionId())
                    .productName(requestItem.getProductName())
                    .optionName(requestItem.getOptionName())
                    .unitPrice(requestItem.getUnitPrice())
                    .quantity(requestItem.getQuantity())
                    .itemPrice(requestItem.getItemPrice())
                    .build();

            orderItemRepository.save(item);
        }

        return OrderResponse.from(savedOrder);
    }

    public boolean reserve(List<OrderItemCreateRequest> request) {

        List<InventoryReserveRequest> reserveItemList = new ArrayList<>();

        for ( OrderItemCreateRequest requestItem : request ) {

            InventoryReserveRequest reserveItem = InventoryReserveRequest
                    .builder()
                    .productId(requestItem.getProductId())
                    .productOptionId(requestItem.getProductOptionId())
                    .quantity(requestItem.getQuantity())
                    .build();

            reserveItemList.add(reserveItem);
        }

        return inventoryClient.reserve(reserveItemList);
    }

    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        return OrderResponse.from(order);
    }

    public List<OrderItemResponse> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId)
                .stream()
                .map(OrderItemResponse::from)
                .toList();
    }
}