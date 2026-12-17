# commerce-hub

주문이 몰리는 상황에서 입장 인원을 제어하는 MSA 기반 커머스 백엔드 개인 프로젝트입니다. (2026.06 ~)

## 주요 기능

- **분산 입장 제어**: Redis Lua Script로 정원 확인과 입장 처리를 원자적으로 수행 (정원 100명)
- **입장권 발급**: RSA(RS256)로 서명한 JWT 입장권, 유효 시간 10분
- **장애 복구**: 입장권 발급이 30초 이상 멈춘 사용자를 기존 대기번호로 복구, 최대 3회 재시도
- **이벤트 재처리**: 1분 이상 ACK되지 않은 Redis Stream 이벤트를 XCLAIM으로 회수
- **재고 동시성 제어**: 조건부 UPDATE로 재고 초과 예약 방지

## 입장 흐름

1. 로그인하면 auth가 로그인 JWT를 발급합니다.
2. `POST /waiting/register`로 대기열에 등록하면 Redis Stream에 이벤트가 발행됩니다.
3. worker가 빈자리를 확인하고 대기 순서대로 입장권을 발급합니다.
4. `GET /waiting/status`로 대기 순번 또는 입장권을 조회합니다.
5. 주문할 때 `X-Admission-Token` 헤더로 입장권을 보내면 order가 검증합니다.
6. `POST /waiting/complete`를 호출하거나 입장권이 만료되면 자리가 반환됩니다.

## 서비스 구성

| 서비스 | 포트 | 역할 |
|---|---|---|
| gateway | 8088 | 라우팅, 로그인 JWT 검증 |
| auth | 8087 | 로그인, JWT 발급 |
| waiting | 8086 | 대기 등록, 상태 조회 |
| worker | - | 입장 처리, 입장권 발급, 장애 복구 |
| order | 8084 | 입장권 검증, 주문 |
| inventory | 8083 | 재고 예약 |
| user | 8080 | 회원 |
| product | 8081 | 상품 |
| payment | 8082 | 결제 |
| delivery | 8085 | 배송 |

## 기술 스택

Java 17, Spring Boot, Spring Security, Spring Cloud Gateway, JPA, MySQL 8.0, Redis 7.4, Docker Compose, k6

## 실행 방법

1. 루트에 `.env` 파일을 만듭니다.

   ```
   MYSQL_ROOT_PASSWORD=사용할_비밀번호
   ```

2. `auth`, `admission` 폴더에 RSA 키를 각각 만들고, `docker-compose.yml`의 키 경로를 본인 환경에 맞게 바꿉니다.

   ```bash
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
   openssl pkey -in private.pem -pubout -out public.pem
   ```

3. 빌드하고 실행합니다.

   ```bash
   for dir in auth delivery gateway inventory order payment product user waiting worker; do
     (cd "$dir" && ./gradlew clean build -x test)
   done
   docker compose up -d --build
   ```
   처음 실행하면 `db/` 폴더의 SQL로 테이블과 샘플 데이터가 자동으로 만들어집니다.

## 테스트

- API 요청 예시: `api-test.http`
- 대기열 부하 테스트(110명 동시 등록): `k6 run performance-test/k6/waiting-rank.js`

## Author

김경원 ([BingBong1999](https://github.com/BingBong1999))
