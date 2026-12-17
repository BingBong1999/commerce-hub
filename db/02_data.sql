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