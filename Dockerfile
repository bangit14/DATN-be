# ---------- Build stage ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Dùng Google Maven Central mirror để tránh lỗi 429 Too Many Requests từ repo.maven.apache.org trên Render
RUN mkdir -p /root/.m2 && printf '%s\n' \
    '<settings><mirrors><mirror>' \
    '<id>google-maven-central</id>' \
    '<name>Google Maven Central Mirror</name>' \
    '<url>https://maven-central.storage-download.googleapis.com/maven2</url>' \
    '<mirrorOf>central</mirrorOf>' \
    '</mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY pom.xml .
COPY mvnw .
COPY mvnw.cmd .
COPY .mvn .mvn
RUN mvn -B -q dependency:go-offline || true

COPY src src

RUN mvn -B -DskipTests clean package
RUN sh -c 'JAR=$(ls -1 target/*.jar | grep -vE "(sources|javadoc)\\.jar$" | head -n 1) && cp "$JAR" /workspace/app.jar'

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/app.jar /app/app.jar

EXPOSE 8080
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
