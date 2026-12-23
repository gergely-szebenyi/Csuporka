# Container image of the backend. Build it from the repository root, because the backend
# build also needs contract/ and the shared version catalog:
#
#   docker build -f backend/Dockerfile -t csuporka-backend .
#
# The image sets no Spring profile: give one at `docker run` (see backend/README.md).

# Build stage: compiles the contract and the backend and packages the runnable jar.
# The tests do not run here; they run in `./gradlew build` and in CI.
FROM azul-zulu:25-jdk AS build
WORKDIR /workspace
COPY gradle/libs.versions.toml gradle/
COPY contract contract
COPY backend backend
WORKDIR /workspace/backend
# The cache mount keeps Gradle's downloads between builds; it never ends up in the image.
# bootJar also writes a non-runnable "-plain" jar, so pick the other one.
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :app:bootJar --no-daemon --console=plain \
 && find app/build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /workspace/app.jar \;

# Runtime stage: only a headless Java 25 runtime and the jar.
FROM azul-zulu:25-jre-headless
RUN useradd --system --no-create-home --shell /usr/sbin/nologin csuporka
WORKDIR /opt/csuporka
COPY --from=build /workspace/app.jar app.jar
USER csuporka
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
