import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = 'http://localhost:8088';

export const options = {
    scenarios: {
        waiting_test: {
            // 각 가상 사용자별 반복 횟수를 고정하는 실행 방식
            executor: 'per-vu-iterations',

            // 동시에 실행할 가상 사용자 수
            vus: 110,

            // 각 가상 사용자의 시나리오 실행 횟수
            // 중복 회원가입 및 대기 등록 방지를 위해 1회로 제한
            iterations: 1,
        },
    },
};

export default function () {

    // __VU: k6가 각 가상 사용자에게 부여한 고유 번호
    const email = `test${__VU}@test.com`;
    const password = 'test1234';

    const headers = {
        'Content-Type': 'application/json',
    };

    // 1. 회원가입
    const signup = http.post(`${BASE_URL}/users`, JSON.stringify({
        id: `test${__VU}`,
        email: email,
        password: password,
        name: `테스트${__VU}`,
        phone: `010${String(__VU).padStart(8, '0')}`
    }), { headers });


    console.log(`회원가입: ${signup.status}, ${signup.body}`);

    // 2. 로그인 및 ACCESS JWT 발급 요청
    const login = http.post(`${BASE_URL}/auth/login`, JSON.stringify({
        userId: `test${__VU}`,
        password: password
    }), { headers });


    // 로그인 응답 코드 및 실패 원인 확인
    if (login.status !== 200) {
        console.log(`status=${login.status}, body=${login.body}`);
    }

    // 로그인 응답의 HTTP 상태 코드가 200인지 검증
    // 로그인에 실패하면 해당 사용자의 테스트 종료
    if (!check(login, {
        '로그인 성공': (res) => res.status === 200
    })) {
        return;
    }

    // 로그인 응답 JSON에서 ACCESS JWT 추출
    const token = login.json('accessToken');

    // 기존 Content-Type에 Authorization 헤더 추가
    const authHeaders = {
        ...headers,
        Authorization: `Bearer ${token}`
    };

    // 3. 대기열 등록
    // 인증된 사용자를 Redis 대기열에 등록
    // 요청 본문은 필요하지 않으므로 null 전달
    // Worker가 빈 입장 슬롯을 확인하여 입장 처리
    http.post(`${BASE_URL}/waiting/register`, null, {
        headers: authHeaders
    });

    // 4. 대기 상태 및 실시간 대기 순번 조회
    // 입장 여부, ADMISSION JWT, waitingRank 확인
    const status = http.get(`${BASE_URL}/waiting/status`, {
        headers: authHeaders
    });

    // 5. 사용자별 응답 결과를 k6 콘솔에 출력
    console.log(`${email}: ${status.body}`);
}