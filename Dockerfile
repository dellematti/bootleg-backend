FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN MAVEN_OPTS="-Xmx512m -XX:MaxMetaspaceSize=256m" mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
RUN useradd --system --uid 10001 --create-home appuser
WORKDIR /app
COPY --from=build /workspace/target/bootleg-*.jar /app/app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65.0", "-XX:InitialRAMPercentage=25.0", "-XX:+UseSerialGC", "-jar", "/app/app.jar"]
