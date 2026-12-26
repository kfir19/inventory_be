FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

# Production defaults. The frontend nginx container reaches this service as
# host "api" on port 8081, and MongoDB is reached as host "mongodb".
# Compose or docker run can still override these with environment variables.
ENV SERVER_PORT=8081
ENV SPRING_DATA_MONGODB_HOST=mongodb
ENV SPRING_DATA_MONGODB_PORT=27017
ENV SPRING_DATA_MONGODB_DATABASE=inventory

EXPOSE 8081
ENTRYPOINT ["java","-jar","/app.jar"]
