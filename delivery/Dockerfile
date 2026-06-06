# Java 17이 설치된 리눅스 이미지 사용
FROM eclipse-temurin:17-jdk

# 컨테이너 내부 작업 디렉토리 생성 및 이동
WORKDIR /app

# 빌드된 Spring Boot Jar 파일을 컨테이너로 복사
# 예: build/libs/user-0.0.1.jar → /app/app.jar
COPY build/libs/*.jar app.jar

# 컨테이너 시작 시 실행할 명령
# java -jar app.jar 실행
ENTRYPOINT ["java", "-jar", "app.jar"]