# Imagen multi-etapa: build del frontend + build de Spring Boot + runtime minimo.
# El resultado es UN contenedor que sirve el sitio publico y la SPA del panel.

# ---------- Etapa 1: frontend (React + TypeScript) ----------
FROM node:22-alpine AS frontend
WORKDIR /app
# corepack activa el pnpm de la version fijada en package.json (campo packageManager).
RUN corepack enable
COPY frontend/package.json frontend/pnpm-lock.yaml ./
RUN pnpm install --frozen-lockfile
COPY frontend/ ./
RUN pnpm run build

# ---------- Etapa 2: build de Spring Boot ----------
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src ./src
# La SPA compilada se copia a los recursos estaticos y se sirve desde /admin
COPY --from=frontend /app/dist ./src/main/resources/static/admin
RUN mvn -B package -DskipTests

# ---------- Etapa 3: runtime ----------
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S rbc && adduser -S rbc -G rbc
WORKDIR /app
COPY --from=backend /app/target/redesblockchain-0.1.0.jar app.jar
RUN mkdir -p /var/lib/rbc/media && chown -R rbc:rbc /var/lib/rbc
USER rbc
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
