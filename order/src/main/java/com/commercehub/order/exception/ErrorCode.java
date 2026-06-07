package com.commercehub.order.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    OUT_OF_STOCK("ORDER_001", "재고가 부족합니다."),
    RESERVE_FAILED("ORDER_002", "재고 예약에 실패하였습니다."),
    ORDER_NOT_FOUND("ORDER_003", "주문을 찾을 수 없습니다.");

    private final String code;
    private final String message;
}