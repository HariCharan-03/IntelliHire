#!/bin/bash
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
cd "$DIR"
export PATH="/opt/homebrew/bin:$PATH"

echo "=========================================================="
echo "  IntelliHire — AI-Powered Recruitment Platform (JavaFX)   "
echo "=========================================================="

# Ensure MySQL is running on port 3307
if ! nc -z 127.0.0.1 3307 2>/dev/null; then
    echo "Starting MySQL database on port 3307..."
    ./scripts/start_db.sh
    sleep 2
fi

echo "Launching IntelliHire Desktop Application..."
if [ -f "target/intellihire-platform-1.0.0.jar" ]; then
    java -jar target/intellihire-platform-1.0.0.jar
else
    mvn javafx:run
fi
