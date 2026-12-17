SET NAMES utf8mb4;
USE commerce;

-- =============================================
-- Commerce Hub DB - MSA 도메인 구조
-- =============================================

CREATE DATABASE IF NOT EXISTS commerce
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE commerce;

-- =============================================
-- 1. 유저 도메인 (user)
-- =============================================

CREATE TABLE user
(
    id         VARCHAR(20)  NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL COMMENT '암호화된 비밀번호',
    name       VARCHAR(100) NOT NULL,
    phone      VARCHAR(20),
    status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | SUSPENDED | WITHDRAWN',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='유저';

CREATE TABLE user_address
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL COMMENT 'user.id 참조 (FK 없음)',
    alias      VARCHAR(50) COMMENT '집, 회사 등',
    recipient  VARCHAR(100) NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    zipcode    VARCHAR(10)  NOT NULL,
    address1   VARCHAR(255) NOT NULL,
    address2   VARCHAR(255),
    is_default TINYINT(1)   NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='유저 배송지';

-- =============================================
-- 2. 상품 도메인 (product)
-- =============================================

CREATE TABLE product_category
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    parent_id  BIGINT COMMENT '상위 카테고리 (self-ref, FK 없음)',
    name       VARCHAR(100) NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='상품 카테고리';

CREATE TABLE product
(
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    category_id BIGINT         NOT NULL COMMENT 'product_category.id 참조 (FK 없음)',
    name        VARCHAR(255)   NOT NULL,
    description TEXT,
    base_price  DECIMAL(12, 2) NOT NULL,
    status      VARCHAR(20)    NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE | SUSPENDED | DELETED',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='상품';

CREATE TABLE product_option
(
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    product_id   BIGINT         NOT NULL COMMENT 'product.id 참조 (FK 없음)',
    option_name  VARCHAR(100)   NOT NULL COMMENT '색상, 사이즈 등',
    option_value VARCHAR(100)   NOT NULL COMMENT 'Red, XL 등',
    extra_price  DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='상품 옵션';

-- =============================================
-- 3. 재고 도메인 (inventory)
-- =============================================

CREATE TABLE inventory
(
    id                BIGINT   NOT NULL AUTO_INCREMENT,
    product_id        BIGINT   NOT NULL COMMENT 'product.id 참조 (FK 없음)',
    product_option_id BIGINT COMMENT 'product_option.id 참조 (FK 없음), NULL=옵션 없음',
    quantity          INT      NOT NULL DEFAULT 0,
    reserved_qty      INT      NOT NULL DEFAULT 0 COMMENT '주문 예약 수량',
    created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_inventory_product_option (product_id, product_option_id)
) ENGINE = InnoDB COMMENT ='재고';

CREATE TABLE inventory_history
(
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    inventory_id   BIGINT      NOT NULL COMMENT 'inventory.id 참조 (FK 없음)',
    change_type    VARCHAR(30) NOT NULL COMMENT 'INBOUND | OUTBOUND | ADJUST | RESERVE | RESERVE_CANCEL',
    quantity_delta INT         NOT NULL COMMENT '변화량 (음수 가능)',
    reason         VARCHAR(255),
    ref_id         BIGINT COMMENT '관련 주문 ID 등',
    created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='재고 변동 이력';

-- =============================================
-- 4. 주문 도메인 (order)
-- =============================================

CREATE TABLE orders
(
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    user_id        BIGINT         NOT NULL COMMENT 'user.id 참조 (FK 없음)',
    order_no       VARCHAR(50)    NOT NULL UNIQUE COMMENT '주문번호 (사람이 읽는 식별자)',
    status         VARCHAR(30)    NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING | PAID | PREPARING | SHIPPING | DELIVERED | CANCELLED | REFUNDED',
    total_price    DECIMAL(12, 2) NOT NULL,
    discount_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    final_price    DECIMAL(12, 2) NOT NULL,
    receiver_name  VARCHAR(100)   NOT NULL,
    receiver_phone VARCHAR(20)    NOT NULL,
    zipcode        VARCHAR(10)    NOT NULL,
    address1       VARCHAR(255)   NOT NULL,
    address2       VARCHAR(255),
    memo           VARCHAR(500),
    created_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='주문';

CREATE TABLE order_item
(
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    order_id          BIGINT         NOT NULL COMMENT 'orders.id 참조 (FK 없음)',
    product_id        BIGINT         NOT NULL COMMENT 'product.id 참조 (FK 없음)',
    product_option_id BIGINT COMMENT 'product_option.id 참조 (FK 없음)',
    product_name      VARCHAR(255)   NOT NULL COMMENT '주문 시점 상품명 스냅샷',
    option_name       VARCHAR(100) COMMENT '주문 시점 옵션명 스냅샷',
    unit_price        DECIMAL(12, 2) NOT NULL COMMENT '주문 시점 단가 스냅샷',
    quantity          INT            NOT NULL,
    item_price        DECIMAL(12, 2) NOT NULL COMMENT 'unit_price * quantity',
    created_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='주문 상품';

-- =============================================
-- 5. 결제 도메인 (payment)
-- =============================================

CREATE TABLE payment
(
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    order_id      BIGINT         NOT NULL COMMENT 'orders.id 참조 (FK 없음)',
    payment_key   VARCHAR(255) COMMENT 'PG사 거래 키',
    method        VARCHAR(30)    NOT NULL COMMENT 'CARD | VIRTUAL_ACCOUNT | TRANSFER | POINT',
    status        VARCHAR(30)    NOT NULL DEFAULT 'READY' COMMENT 'READY | IN_PROGRESS | DONE | FAILED | CANCELLED | PARTIAL_CANCELLED',
    amount        DECIMAL(12, 2) NOT NULL,
    approved_at   DATETIME COMMENT '결제 승인 시각',
    failed_reason VARCHAR(500) COMMENT '실패 사유',
    raw_response  JSON COMMENT 'PG사 원본 응답',
    created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='결제';

CREATE TABLE payment_cancel
(
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    payment_id    BIGINT         NOT NULL COMMENT 'payment.id 참조 (FK 없음)',
    cancel_amount DECIMAL(12, 2) NOT NULL,
    reason        VARCHAR(500)   NOT NULL,
    cancelled_at  DATETIME COMMENT '취소 처리 시각',
    created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='결제 취소';

-- =============================================
-- 6. 배송 도메인 (delivery)
-- =============================================

CREATE TABLE delivery
(
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    order_id      BIGINT      NOT NULL COMMENT 'orders.id 참조 (FK 없음)',
    courier       VARCHAR(50) COMMENT '택배사 코드 (CJ, LOTTE, HANJIN 등)',
    tracking_no   VARCHAR(100) COMMENT '운송장 번호',
    status        VARCHAR(30) NOT NULL DEFAULT 'READY' COMMENT 'READY | IN_TRANSIT | OUT_FOR_DELIVERY | DELIVERED | FAILED',
    dispatched_at DATETIME COMMENT '출고 시각',
    delivered_at  DATETIME COMMENT '배송 완료 시각',
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='배송';

CREATE TABLE delivery_tracking
(
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    delivery_id BIGINT      NOT NULL COMMENT 'delivery.id 참조 (FK 없음)',
    status      VARCHAR(30) NOT NULL,
    location    VARCHAR(255) COMMENT '현재 위치',
    description VARCHAR(500) COMMENT '배송 메시지',
    tracked_at  DATETIME    NOT NULL,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT ='배송 추적 이력';