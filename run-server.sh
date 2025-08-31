#!/bin/bash

echo "Starting Chat Server..."
echo

# Set classpath
CLASSPATH="target/classes:lib/jackson-databind-2.15.2.jar:lib/jackson-core-2.15.2.jar:lib/jackson-annotations-2.15.2.jar:lib/mysql-connector-java-8.0.33.jar:lib/h2-2.2.224.jar:lib/slf4j-api-2.0.7.jar:lib/logback-classic-1.4.11.jar:lib/logback-core-1.4.11.jar"

# Check if classes exist
if [ ! -d "target/classes" ]; then
    echo "Error: Classes not found. Please run build.sh first."
    exit 1
fi

# Run the server
java -cp "$CLASSPATH" com.chatapp.server.ChatServer
