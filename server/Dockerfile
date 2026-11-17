FROM gradle:8.14.3-jdk17 AS build
WORKDIR /src
COPY . .
RUN gradle installDist --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/build/install/rickmorty-ai-proxy .
USER 1000
CMD ["bin/rickmorty-ai-proxy"]
