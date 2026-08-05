FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/document-search-service-0.1.0.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
