import http from 'k6/http';
import { sleep, check } from 'k6';  // sleep: 대기, check: 응답 검증

export const options = {
    vus: 1000,        // 동시에 동작하는 가상 사용자 수 1000명
    duration: '1m',   // 테스트를 1분 동안 실행

    thresholds: {
        // 전체 요청 중 실패율이 1% 미만이어야 테스트 성공
        http_req_failed: ['rate<0.01'],

        // 전체 요청 중 95%가 500ms 안에 응답해야 함
        http_req_duration: ['p(95)<500'],
    },
};

// Waiting Service 주소
const BASE_URL = 'http://localhost:8086';

export default function () {

    // 각 가상 사용자에게 고유한 userId 부여
    // VU 1 → userId 1
    // VU 2 → userId 2 ...
    const userId = __VU;

    // 최초 1회 대기열 등록 요청
    const enterResponse = http.post(
        `${BASE_URL}/waiting/enter?userId=${userId}`
    );

    // 대기열 등록 API가 HTTP 200을 반환했는지 확인
    check(enterResponse, {
        '대기열 등록 성공': (r) => r.status === 200,
    });


    // ENTERED 상태가 될 때까지 계속 상태 조회
    while (true) {

        // 실제 클라이언트 polling처럼 3초 기다림
        sleep(3);


        // 현재 내 대기 상태/대기번호 조회
        const response = http.get(
            `${BASE_URL}/waiting/status?userId=${userId}`
        );


        // 상태 조회 API가 정상 응답했는지 확인
        check(response, {
            '상태 조회 성공': (r) => r.status === 200,
        });


        // 서버 오류 등이 발생하면 반복 종료
        if (response.status !== 200) {
            break;
        }


        // JSON 응답을 JavaScript 객체로 변환
        const body = response.json();


        // 내 차례가 되어 ENTERED가 되면
        // 더 이상 상태를 조회할 필요가 없으므로 polling 종료
        if (body.status === 'ENTERED') {
            break;
        }
    }
}