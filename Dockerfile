FROM docker.io/library/eclipse-temurin:21-jre

WORKDIR /app
COPY --chown=10001:10001 target/quarkus-app/ /app/

USER 10001:10001
EXPOSE 8080
CMD ["java", "-Dquarkus.http.host=0.0.0.0", "-jar", "quarkus-run.jar"]