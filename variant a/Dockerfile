FROM eclipse-temurin:17

WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY jmx-config.yml .
COPY jmx_prometheus_javaagent.jar .

RUN apt-get update && apt-get install -y maven && mvn clean package -DskipTests

EXPOSE 8080 8081

CMD ["java", "-javaagent:/app/jmx_prometheus_javaagent.jar=8081:/app/jmx-config.yml", "-jar", "target/variant-a-1.0-SNAPSHOT.jar"]
