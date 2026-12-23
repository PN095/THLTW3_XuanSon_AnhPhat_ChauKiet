FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY web-store/pom.xml web-store/pom.xml
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY product-service/src product-service/src
COPY order-service/src order-service/src
COPY user-service/src user-service/src
COPY eureka-server/src eureka-server/src

RUN mvn -q -DskipTests -pl product-service -am package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /build/product-service/target/product-service-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
