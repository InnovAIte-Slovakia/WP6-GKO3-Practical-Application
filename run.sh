#!/usr/bin/env bash
set -euo pipefail
echo $JAVA_HOME

# Run GKOv3 Spring Boot application from command line
# Based on IntelliJ settings from gkov3/.idea/workspace.xml

cd "$(dirname "$0")"

export PATH="$JAVA_HOME/bin:$PATH"

# Set default values (override as needed)
DMS_ROOT="${DMS_ROOT:-$HOME/dms/gko_v3}"
CERT_DIR="${CERT_DIR:-$HOME/certs}"
PROFILE="${PROFILE:-local}"
LOG_DEV="${LOG_DEV:-true}"

# Database configuration (set these environment variables or edit defaults)
export GKOV3_LOCAL_DB_URL="${GKOV3_LOCAL_DB_URL:-jdbc:postgresql://localhost:5432/gko}"
export GKOV3_USER="${GKOV3_USER:-postgres}"
export GKOV3_PASSWORD="${GKOV3_PASSWORD:-changeit}"

echo "Running GKOv3 with:"
echo "  DMS_ROOT: $DMS_ROOT"
echo "  CERT_DIR: $CERT_DIR"
echo "  PROFILE: $PROFILE"
echo "  LOG_DEV: $LOG_DEV"
echo "  DB_URL: $GKOV3_LOCAL_DB_URL"

# Run the pre-built JAR
java -Ddms.root="$DMS_ROOT" \
  -Djavax.net.ssl.trustStore="$CERT_DIR" \
  -Djavax.net.ssl.trustStorePassword=changeit \
  -Djavax.net.ssl.keyStore="$CERT_DIR" \
  -Djavax.net.ssl.keyStorePassword=changeit \
  -Dspring.profiles.active="$PROFILE" \
  -DLOG_DEV="$LOG_DEV" \
  -jar gkov3/bl/build/libs/gko-0.0.1-SNAPSHOT.jar