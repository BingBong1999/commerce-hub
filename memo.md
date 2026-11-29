
# 🤖 commerce-hub ddl

---

```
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


-- =============================================
-- 샘플 데이터
-- =============================================

-- 1. 유저
INSERT INTO user (id, email, password, name, phone, status)
VALUES (1, 'kim@example.com', '$2a$10$hashedpw1', '김철수', '010-1111-2222', 'ACTIVE'),
(2, 'lee@example.com', '$2a$10$hashedpw2', '이영희', '010-3333-4444', 'ACTIVE'),
(3, 'park@example.com', '$2a$10$hashedpw3', '박민준', '010-5555-6666', 'ACTIVE');

INSERT INTO user_address (id, user_id, alias, recipient, phone, zipcode, address1, address2, is_default)
VALUES (1, 1, '집', '김철수', '010-1111-2222', '06235', '서울특별시 강남구 테헤란로 1길', '101동 202호', 1),
(2, 2, '집', '이영희', '010-3333-4444', '13529', '경기도 성남시 분당구 판교로 1', '아파트 305호', 1),
(3, 2, '회사', '이영희', '010-3333-4444', '06141', '서울특별시 강남구 봉은사로 1', '7층', 0),
(4, 3, '집', '박민준', '010-5555-6666', '48060', '부산광역시 해운대구 센텀북대로 1', '202호', 1);

-- 2. 상품 카테고리
INSERT INTO product_category (id, parent_id, name, sort_order)
VALUES (1, NULL, '의류', 1),
(2, NULL, '전자기기', 2),
(3, 1, '상의', 1),
(4, 1, '하의', 2),
(5, 2, '스마트폰', 1),
(6, 2, '노트북', 2);

-- 3. 상품
INSERT INTO product (id, category_id, name, description, base_price, status)
VALUES (1, 3, '클래식 코튼 티셔츠', '순면 소재의 기본 티셔츠', 19900.00, 'ON_SALE'),
(2, 3, '린넨 셔츠', '여름용 린넨 소재 셔츠', 39900.00, 'ON_SALE'),
(3, 4, '슬림핏 청바지', '슬림핏 스트레치 데님', 59900.00, 'ON_SALE'),
(4, 5, '갤럭시 S25', '최신 안드로이드 플래그십 스마트폰', 1299000.00, 'ON_SALE'),
(5, 6, '맥북 에어 M4', '애플 실리콘 탑재 경량 노트북', 1890000.00, 'ON_SALE');

/* 10000 개 상품 추가 */
SET SESSION cte_max_recursion_depth = 10000;

INSERT INTO product
(category_id, name, description, base_price, status)
WITH RECURSIVE numbers AS (
SELECT 1 n
UNION ALL
SELECT n + 1
FROM numbers
WHERE n < 10000
)
SELECT
FLOOR(1 + RAND() * 100),
CONCAT('상품', n),
CONCAT('상품설명', n),
ROUND(1000 + RAND() * 100000, 2),
'ON_SALE'
FROM numbers;

-- 4. 상품 옵션
INSERT INTO product_option (id, product_id, option_name, option_value, extra_price)
VALUES (1, 1, '색상', '화이트', 0.00),
(2, 1, '색상', '블랙', 0.00),
(3, 1, '사이즈', 'S', 0.00),
(4, 1, '사이즈', 'M', 0.00),
(5, 1, '사이즈', 'L', 0.00),
(6, 3, '사이즈', '28', 0.00),
(7, 3, '사이즈', '30', 0.00),
(8, 3, '사이즈', '32', 0.00),
(9, 4, '색상', '팬텀블랙', 0.00),
(10, 4, '색상', '아이보리', 0.00),
(11, 4, '용량', '128GB', 0.00),
(12, 4, '용량', '256GB', 110000.00),
(13, 5, '색상', '스페이스그레이', 0.00),
(14, 5, '색상', '실버', 0.00),
(15, 5, '저장용량', '256GB', 0.00),
(16, 5, '저장용량', '512GB', 330000.00);

-- 5. 재고
INSERT INTO inventory (id, product_id, product_option_id, quantity, reserved_qty)
VALUES (1, 1, 1, 50, 2),
(2, 1, 2, 40, 1),
(3, 1, 3, 30, 0),
(4, 1, 4, 60, 3),
(5, 1, 5, 25, 0),
(6, 2, NULL, 80, 0),
(7, 3, 6, 20, 1),
(8, 3, 7, 35, 2),
(9, 3, 8, 15, 0),
(10, 4, 9, 100, 5),
(11, 4, 10, 80, 3),
(12, 4, 11, 60, 4),
(13, 4, 12, 120, 4),
(14, 5, 13, 30, 1),
(15, 5, 14, 25, 0),
(16, 5, 15, 20, 1),
(17, 5, 16, 35, 0);

INSERT INTO inventory_history (inventory_id, change_type, quantity_delta, reason, ref_id)
VALUES (10, 'INBOUND', 100, '초기 입고', NULL),
(10, 'RESERVE', -5, '주문 예약', 1),
(13, 'INBOUND', 120, '초기 입고', NULL),
(13, 'RESERVE', -4, '주문 예약', 2),
(1, 'INBOUND', 50, '초기 입고', NULL),
(1, 'RESERVE', -2, '주문 예약', 3);

-- 6. 주문
INSERT INTO orders (id, user_id, order_no, status, total_price, discount_price, final_price,
receiver_name, receiver_phone, zipcode, address1, address2, memo)
VALUES (1, 1, 'ORD-20250601-00001', 'DELIVERED', 1299000.00, 0.00, 1299000.00,
'김철수', '010-1111-2222', '06235', '서울특별시 강남구 테헤란로 1길', '101동 202호', NULL),
(2, 2, 'ORD-20250601-00002', 'PAID', 1890000.00, 50000.00, 1840000.00,
'이영희', '010-3333-4444', '13529', '경기도 성남시 분당구 판교로 1', '아파트 305호', '부재시 경비실 맡겨주세요'),
(3, 1, 'ORD-20250602-00003', 'SHIPPING', 79800.00, 0.00, 79800.00,
'김철수', '010-1111-2222', '06235', '서울특별시 강남구 테헤란로 1길', '101동 202호', NULL);

INSERT INTO order_item (order_id, product_id, product_option_id, product_name, option_name, unit_price, quantity,
item_price)
VALUES (1, 4, 9, '갤럭시 S25', '팬텀블랙 128GB', 1299000.00, 1, 1299000.00),
(2, 5, 14, '맥북 에어 M4', '실버 256GB', 1890000.00, 1, 1890000.00),
(3, 1, 2, '클래식 코튼 티셔츠', '블랙 M', 19900.00, 1, 19900.00),
(3, 3, 7, '슬림핏 청바지', '30', 59900.00, 1, 59900.00);


DELETE FROM ORDER_ITEM;

INSERT INTO order_item (
order_id,
product_id,
product_option_id,
product_name,
option_name,
unit_price,
quantity,
item_price
)
WITH RECURSIVE product_numbers AS (
SELECT 1 AS product_id
UNION ALL
SELECT product_id + 1
FROM product_numbers
WHERE product_id < 50
),
quantity_numbers AS (
SELECT 1 AS seq
UNION ALL
SELECT seq + 1
FROM quantity_numbers
WHERE seq < 50
)
SELECT
product_id * 1000 + seq,
product_id,
NULL,
CONCAT('상품', product_id),
NULL,
10000,
1,
10000
FROM product_numbers p
JOIN quantity_numbers q
ON q.seq <= p.product_id;

-- 7. 결제
INSERT INTO payment (id, order_id, payment_key, method, status, amount, approved_at)
VALUES (1, 1, 'toss_pay_key_001', 'CARD', 'DONE', 1299000.00, '2025-06-01 10:15:00'),
(2, 2, 'toss_pay_key_002', 'CARD', 'DONE', 1840000.00, '2025-06-01 11:30:00'),
(3, 3, 'toss_pay_key_003', 'TRANSFER', 'IN_PROGRESS', 79800.00, NULL);

-- 8. 배송
INSERT INTO delivery (id, order_id, courier, tracking_no, status, dispatched_at, delivered_at)
VALUES (1, 1, 'CJ', '123456789012', 'DELIVERED', '2025-06-01 15:00:00', '2025-06-03 12:30:00'),
(2, 2, 'LOTTE', '987654321098', 'OUT_FOR_DELIVERY', '2025-06-02 09:00:00', NULL),
(3, 3, NULL, NULL, 'READY', NULL, NULL);

INSERT INTO delivery_tracking (delivery_id, status, location, description, tracked_at)
VALUES (1, 'IN_TRANSIT', '서울 강남', '상품이 배송 중입니다', '2025-06-01 18:00:00'),
(1, 'OUT_FOR_DELIVERY', '서울 강남', '배송 기사님이 배달 중입니다', '2025-06-03 10:00:00'),
(1, 'DELIVERED', '서울 강남', '배송이 완료되었습니다', '2025-06-03 12:30:00'),
(2, 'IN_TRANSIT', '경기 성남', '상품이 배송 중입니다', '2025-06-02 14:00:00'),
(2, 'OUT_FOR_DELIVERY', '경기 성남', '배송 기사님이 배달 중입니다', '2025-06-03 08:30:00');


CREATE TABLE waiting_queue (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
user_id BIGINT NOT NULL,
status VARCHAR(20) NOT NULL,
created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
entered_at DATETIME NULL,
completed_at DATETIME NULL
);
```

# 🤖 commerce-hub 포트번호

---

- user 8080
- product 8081
- payment 8082
- inventory	8083
- order 8084
- delivery	8085
- waiting 8086
- auth 8087
- gateway 8088
- mysql 3306

for dir in auth delivery gateway inventory order payment product user waiting worker; do
(cd "$dir" && ./gradlew clean build -x test)
done

docker exec commercehub-redis redis-cli FLUSHALL