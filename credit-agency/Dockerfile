FROM eclipse-temurin:25-jre-alpine
LABEL maintainer="Hendi Santika <hendisantika@gmail.com>"
VOLUME /tmp
ENV JAVA_OPTS=""
ENV SPRING_APPLICATION_JSON='{"spring": {"rabbitmq": {"host": "localrabbit", "addresses": "rabbit-mq"}}}'
COPY target/credit-agency-0.0.1-SNAPSHOT.jar /app.jar
EXPOSE 8081
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app.jar"]
