FROM eclipse-temurin:21-jre-alpine

ARG artifact=target/EventREST.jar

WORKDIR /opt/app

COPY ${artifact} app.jar

ENTRYPOINT ["java","-jar","app.jar"]
