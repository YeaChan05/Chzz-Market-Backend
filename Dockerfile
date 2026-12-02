FROM eclipse-temurin:17-jre

ARG JAR_FILE=market/build/libs/market-*-SNAPSHOT.jar

COPY ${JAR_FILE} app.jar

ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-jar", "/app.jar"]

EXPOSE 8080
