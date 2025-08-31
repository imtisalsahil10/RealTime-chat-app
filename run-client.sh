#!/bin/bash

echo "Starting Chat Client..."
echo

# Set classpath
CLASSPATH="target/classes:lib/jackson-databind-2.15.2.jar:lib/jackson-core-2.15.2.jar:lib/jackson-annotations-2.15.2.jar:lib/mysql-connector-java-8.0.33.jar:lib/h2-2.2.224.jar:lib/slf4j-api-2.0.7.jar:lib/logback-classic-1.4.11.jar:lib/logback-core-1.4.11.jar"

# Check if classes exist
if [ ! -d "target/classes" ]; then
    echo "Error: Classes not found. Please run build.sh first."
    exit 1
fi

# Check if server is running (optional)
echo "Make sure the server is running before starting the client."
echo

# Run the client
java -cp "$CLASSPATH" com.chatapp.client.ChatClient
