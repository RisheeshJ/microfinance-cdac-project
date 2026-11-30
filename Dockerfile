# ------------------------------------------------------------------
# Dockerfile: the recipe that turns this project into a running container.
# It has two stages so the final image is small.
# ------------------------------------------------------------------

# ---- Stage 1: BUILD (has Maven + Java 21, compiles the project into a .jar file) ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# copy only pom.xml first and download libraries; Docker remembers this step,
# so later rebuilds are much faster when only the code changed
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

# now copy the source code and build the jar (tests are skipped here; run them in IntelliJ)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- Stage 2: RUN (only Java 21 + the finished jar) ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
# user.timezone makes "today" follow Indian time inside the container (penalties depend on dates)
ENTRYPOINT ["java", "-Duser.timezone=Asia/Kolkata", "-jar", "app.jar"]
