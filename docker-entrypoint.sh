#!/bin/bash
set -e

# ---------------------------------------------------------------------------
# LetsGo Travel - Docker Entrypoint
# Configures Tomcat port and database connection from environment variables
# before starting Tomcat.
# ---------------------------------------------------------------------------

# Render.com injects PORT automatically (default 10000).
PORT="${PORT:-10000}"

echo "==> Configuring Tomcat to listen on port $PORT"
# Replace the HTTP connector port in Tomcat's server.xml
sed -i "s/port=\"8080\" protocol=\"HTTP\/1\.1\"/port=\"$PORT\" protocol=\"HTTP\/1.1\"/" \
    /usr/local/tomcat/conf/server.xml

# ---------------------------------------------------------------------------
# Database configuration via environment variables:
#   DB_URL       - Full JDBC URL, e.g. jdbc:mysql://host:3306/letsgo?useSSL=true
#   DB_USERNAME  - Database username
#   DB_PASSWORD  - Database password
# ---------------------------------------------------------------------------
HIBERNATE_CFG="/usr/local/tomcat/webapps/ROOT/WEB-INF/classes/com/devcula/resources/hibernate.cfg.xml"

if [ -n "$DB_URL" ]; then
    echo "==> Setting database URL: $DB_URL"
    sed -i "s|<property name=\"hibernate.connection.url\">.*</property>|<property name=\"hibernate.connection.url\">${DB_URL}</property>|g" "$HIBERNATE_CFG"
fi

if [ -n "$DB_USERNAME" ]; then
    echo "==> Setting database username"
    sed -i "s|<property name=\"hibernate.connection.username\">.*</property>|<property name=\"hibernate.connection.username\">${DB_USERNAME}</property>|g" "$HIBERNATE_CFG"
fi

if [ -n "$DB_PASSWORD" ]; then
    echo "==> Setting database password"
    sed -i "s|<property name=\"hibernate.connection.password\">.*</property>|<property name=\"hibernate.connection.password\">${DB_PASSWORD}</property>|g" "$HIBERNATE_CFG"
fi

echo "==> Starting LetsGo Travel on port $PORT ..."
exec catalina.sh run
