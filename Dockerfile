# --------- Stage 1: build the application with Maven ---------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Pre-fetch dependencies to leverage Docker layer caching.
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# --------- Stage 2: minimal runtime image ---------
FROM eclipse-temurin:21-jre
WORKDIR /app

# JavaFX needs native GTK/X11 libraries to render a window even when the
# JVM only ships the platform-independent javafx-controls/javafx-fxml
# jars pulled by Maven for the linux classifier used at build time.
RUN apt-get update && apt-get install -y --no-install-recommends \
    libgtk-3-0 \
    libxtst6 \
    libxrender1 \
    libxi6 \
    libgl1 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/os-simulator.jar ./os-simulator.jar

# The GUI needs an X server reachable via DISPLAY (see docker-compose.yml
# and README.md for how to forward the host's X11 socket).
ENV DISPLAY=:0
ENTRYPOINT ["java", "-jar", "os-simulator.jar"]
