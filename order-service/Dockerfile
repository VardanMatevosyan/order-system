# ======================================================================================================================
# Dockerfile — order-service
# Multi-stage build: Eclipse Temurin JDK (build) → JRE Alpine (runtime)
#
# Stages:
#   1. builder      — compiles & packages the fat JAR with Gradle
#   2. extractor    — unpacks layered JAR for optimal Docker layer caching
#   3. runtime      — minimal JRE-only Alpine image, runs as non-root user, with tuned JVM flags
# ======================================================================================================================


#-----------------------------------------------------------------------------------------------------------------------
# Stage 1: Build the fat JAR
# This stage is NEVER included in the final image.

FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /build

COPY gradlew ./
COPY gradle gradle
COPY build.gradle ./
COPY settings.gradle ./
COPY gradle.properties ./

RUN chmod +x gradlew
RUN ./gradlew dependencies --no-daemon -q

COPY src ./src

RUN ./gradlew bootJar --no-daemon -x test


#-----------------------------------------------------------------------------------------------------------------------

# Stage 2: Extract Layers
# Spring Boot layertools unpacks the fat JAR into ordered layers:
#   dependencies      — third-party libs  (changes rarely)
#   spring-boot-loader — Spring loader    (changes rarely)
#   snapshot-dependencies — snapshot libs (changes occasionally)
#   application       — your code         (changes often)
#
# Each layer becomes a separate Docker layer, so rebuilds only
# re-push the changed layers (usually just "application").
FROM eclipse-temurin:25-jdk-alpine AS extractor

WORKDIR /extracted

COPY --from=builder /build/build/libs/*.jar app.jar

RUN java -Djarmode=layertools -jar app.jar extract


#-----------------------------------------------------------------------------------------------------------------------

# Stage 3: Runtime
# JRE-only Alpine image — no compiler, no build tools, no JDK.
FROM eclipse-temurin:25-jre-alpine AS runtime

# Security. Never run as root inside a container.
# addgroup -S = system group, adduser -S = system user, -G = add to group, no password, no home dir
RUN addgroup -S orders_group && adduser -S orders_user -G orders_group

WORKDIR /app

# Copy layers in order of change frequency. Least-changed layers first in this way Docker cache is most effective
COPY --from=extractor --chown=orders_user:orders_group /extracted/dependencies ./
COPY --from=extractor --chown=orders_user:orders_group /extracted/spring-boot-loader ./
COPY --from=extractor --chown=orders_user:orders_group /extracted/snapshot-dependencies ./
COPY --from=extractor --chown=orders_user:orders_group /extracted/application ./

# Switch to non-root user
USER orders_user

# Expose port
EXPOSE 8081

# JVM flags
# -XX:+UseContainerSupport      → JVM reads cgroup CPU/memory limits (not host limits)
# -XX:MaxRAMPercentage=75.0     → use 75% of container memory as heap
# -XX:+UseG1GC                  → best GC for most Spring Boot workloads
# -XX:+ExitOnOutOfMemoryError   → crash fast instead of limping on OOM
# -Dfile.encoding=UTF-8         → consistent encoding regardless of OS locale
# -Duser.timezone=UTC           → force UTC (matches TIMESTAMP columns in DB)
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-XX:+ExitOnOutOfMemoryError", \
  "-Dfile.encoding=UTF-8", \
  "-Duser.timezone=UTC", \
  "-cp", \
  ".:dependencies/*:spring-boot-loader/*:snapshot-dependencies/*:application/*", \
  "org.springframework.boot.loader.launch.JarLauncher"]
