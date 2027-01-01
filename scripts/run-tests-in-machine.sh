#!/usr/bin/env bash
# Run Gradle tests inside the podman machine where Testcontainers containers live.
# This bypasses the WSL2 localhost forwarding issue for ephemeral ports.
#
# Usage: ./scripts/run-tests-in-machine.sh [gradle args...]
# Example: ./scripts/run-tests-in-machine.sh :services:identity:test

set -euo pipefail

# Mount the project into the machine (podman machine auto-mounts /mnt/c on WSL)
PROJECT_DIR="/mnt/c/Users/adria/TTGameAssistant/TTGameAssistant"

# Ensure Java is available in the machine
if ! command -v java &>/dev/null; then
    echo "Java not found in podman machine. Installing OpenJDK..."
    sudo dnf install -y java-25-openjdk-devel >/dev/null 2>&1
fi

# Set JAVA_HOME for Gradle (Fedora path)
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk
export PATH="$JAVA_HOME/bin:$PATH"

# Run gradle from the mounted project directory
cd "$PROJECT_DIR"
exec ./gradlew "$@"