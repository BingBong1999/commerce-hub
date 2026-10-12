import http from 'k6/http';
import { check } from 'k6';
import { Counter } from 'k6/metrics';

export const statusCodeCounter = new Counter('status_code_count');

export const options = {
    vus: 300,
    duration: '30s',
};

export default function () {

    const payload = JSON.stringify({
        userId: 1,
        totalPrice: 10000,
        discountPrice: 0,
        finalPrice: 10000,
        receiverName: "홍길동",
        receiverPhone: "01012345678",
        zipcode: "12345",
        address1: "서울시 강남구",
        address2: "테스트",
        memo: "부하테스트",
        items: [
            {
                productId: 1,
                productOptionId: 1,
                productName: "테스트상품",
                optionName: "기본옵션",
                unitPrice: 10000,
                quantity: 1,
                itemPrice: 10000
            }
        ]
    });

    const params = {
        headers: {
            'Content-Type': 'application/json'
        }
    };

    const res = http.post(
        'http://localhost:8088/orders',
        payload,
        params
    );

    statusCodeCounter.add(1, {
        status: String(res.status)
    });

    check(res, {
        'status is 200 or 201': (r) =>
            r.status === 200 || r.status === 201,
    });
}
