# =============================================================
# Stage 1: Compile Java sources
# =============================================================
FROM eclipse-temurin:8-jdk AS builder

WORKDIR /build

# Copy JAR dependencies first (cached layer)
COPY WebContent/WEB-INF/lib/ lib/

# Copy Java source files
COPY src/ src/

# Copy non-Java resources (hibernate.cfg.xml, etc.) preserving package structure
RUN find src -type f ! -name "*.java" | while read f; do \
        dest="classes/$(dirname "$f" | sed 's|^src/||')"; \
        mkdir -p "$dest"; \
        cp "$f" "$dest/"; \
    done

# Compile all Java source files
RUN find src -name "*.java" > sources.txt && \
    CLASSPATH=$(find lib -name "*.jar" | tr '\n' ':') && \
    javac -encoding UTF-8 -cp "$CLASSPATH" -d classes @sources.txt

# =============================================================
# Stage 2: Package and run in Tomcat
# =============================================================
FROM tomcat:9.0-jdk8-openjdk-slim

# Remove default Tomcat webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy app at ROOT context (serves at /)
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/lib

# Copy all frontend static files and WEB-INF config
COPY WebContent/ /usr/local/tomcat/webapps/ROOT/

# Remove stale pre-compiled classes; replace with freshly compiled ones
RUN rm -rf /usr/local/tomcat/webapps/ROOT/WEB-INF/classes
COPY --from=builder /build/classes/ /usr/local/tomcat/webapps/ROOT/WEB-INF/classes/

# Copy startup entrypoint
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

# Render.com routes inbound traffic to the port set by the PORT env var (default 10000)
EXPOSE 10000

ENTRYPOINT ["docker-entrypoint.sh"]
