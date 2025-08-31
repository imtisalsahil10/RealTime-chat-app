#!/bin/bash

echo "Building Chat Application..."
echo

# Create target directory
mkdir -p target/classes

# Set classpath for dependencies
CLASSPATH="lib/jackson-databind-2.15.2.jar:lib/jackson-core-2.15.2.jar:lib/jackson-annotations-2.15.2.jar:lib/mysql-connector-java-8.0.33.jar:lib/h2-2.2.224.jar:lib/slf4j-api-2.0.7.jar:lib/logback-classic-1.4.11.jar:lib/logback-core-1.4.11.jar"

# Compile Java files
echo "Compiling Java source files..."
javac -cp "$CLASSPATH" -d target/classes src/main/java/com/chatapp/model/*.java
javac -cp "$CLASSPATH" -d target/classes src/main/java/com/chatapp/service/*.java
javac -cp "$CLASSPATH" -d target/classes src/main/java/com/chatapp/server/*.java
javac -cp "$CLASSPATH" -d target/classes src/main/java/com/chatapp/client/*.java

if [ $? -eq 0 ]; then
    echo
    echo "Build successful!"
    echo
    echo "To run the server: java -cp \"target/classes:$CLASSPATH\" com.chatapp.server.ChatServer"
    echo "To run the client: java -cp \"target/classes:$CLASSPATH\" com.chatapp.client.ChatClient"
    echo
else
    echo
    echo "Build failed! Please check the error messages above."
    echo
    echo "Note: You need to download the required JAR files to the lib directory."
    echo "See SETUP.md for instructions."
    echo
fi
