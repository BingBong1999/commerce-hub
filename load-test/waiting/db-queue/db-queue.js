    import http from 'k6/http';
    import { check, sleep } from 'k6';

    export const options = {
        vus: 300,
        duration: '30s',
    };

    const BASE_URL = 'http://localhost:8088';

    export default function () {

        // 가상 사용자마다 고유 ID 생성
        const userId = (__VU - 1) * 1000000 + __ITER + 1;

        // 1. 대기열 등록
        const joinRes = http.post(
            `${BASE_URL}/waiting/register?userId=${userId}`
        );

        check(joinRes, {
            '대기열 등록 성공': (r) => r.status === 200,
        });

        // 2. 대기 순번 조회
        const positionRes = http.get(
            `${BASE_URL}/waiting/status?userId=${userId}`
        );

        check(positionRes, {
            '대기 순번 조회 성공': (r) => r.status === 200,
        });

        sleep(1);
    }