import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    scenarios: {
        waiting_queue: {
            executor: 'constant-vus',
            vus: 200,
            duration: '1m',
            gracefulStop: '1m',
        },
    },
};

const BASE_URL = 'http://localhost:8086';
const POLL_SECONDS = 1; // 대기 상태 조회 간격: 1초
const RUN_ID = Date.now();

export default function () {

    const userId = RUN_ID + (__VU - 1) * 1000000 + __ITER;

    // 1. 상태 조회 → 미등록이면 등록 → 입장 허용까지 반복
    while (true) {
        const statusRes = http.get(
            `${BASE_URL}/waiting/status?userId=${userId}`
        );

        const statusOk = check(statusRes, {
            '상태 조회 성공': (r) => r.status === 200,
        });

        if (!statusOk) {
            console.error(
                `[상태 조회 실패] userId=${userId}, ` +
                `HTTP=${statusRes.status}, ` +
                `body=${JSON.stringify(statusRes.body)}, ` +
                `error=${statusRes.error || ''}`
            );

            sleep(POLL_SECONDS);
            continue;
        }

        // 조회 실패 시 잠시 기다렸다가 재시도
        if (!statusOk) {
            sleep(POLL_SECONDS);
            continue;
        }

        let waiting;

        try {
            const body = (statusRes.body || '').trim();
            waiting = body === '' ? null : statusRes.json();
        } catch {
            check(statusRes, {
                '상태 응답 JSON 파싱 성공': () => false,
            });

            sleep(POLL_SECONDS);
            continue;
        }

        // 2. 미등록 사용자라면 대기열에 등록
        if (waiting === null) {
            const registerRes = http.post(
                `${BASE_URL}/waiting/register?userId=${userId}`
            );

            const registered = check(registerRes, {
                '대기열 등록 성공': (r) => r.status === 200,
            });

            if (!registered) {
                sleep(1);
                return;
            }

            sleep(POLL_SECONDS);
            continue;
        }

        // 3. WAITING이면 대기 유지
        if (waiting.status === 'WAITING') {
            sleep(POLL_SECONDS);
            continue;
        }

        // 4. ACCEPTED이면 입장 허용 → 조회 반복 종료
        if (waiting.status === 'ACCEPTED') {
            break;
        }

        check(waiting, {
            '상태가 WAITING 또는 ACCEPTED': () => false,
        });

        sleep(1);
        return;
    }

    // 5. 입장한 사용자가 작업하는 시간: 5~15초
    sleep(5 + Math.random() * 10);

// 6. 작업을 마친 사용자가 완료 요청
    const completeRes = http.get(
        `${BASE_URL}/waiting/complete?userId=${userId}`
    );

// check 결과를 completed 변수에 저장
    const completed = check(completeRes, {
        '대기열 완료 성공': (r) => r.status === 200,
    });

// 완료 요청 실패 시 HTTP 상태와 응답 본문 출력
    if (!completed) {
        console.error(
            `완료 실패: userId=${userId}, ` +
            `status=${completeRes.status}, ` +
            `body=${completeRes.body}, ` +
            `error=${completeRes.error || ''}`
        );
    }

    sleep(1);
}