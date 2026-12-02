# 1단계: 프론트엔드(React) 빌드
FROM node:22-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2단계: 프론트 빌드 결과를 static 폴더에 넣고 스프링 부트 jar 만들기
FROM eclipse-temurin:21-jdk AS backend
WORKDIR /app/backend
COPY backend/ ./
COPY --from=frontend /app/frontend/dist/ src/main/resources/static/
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# 3단계: 실행용 이미지 (JRE만 담아 가볍게)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/backend/build/libs/*.jar app.jar
ENV TZ=Asia/Seoul
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]