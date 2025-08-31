# Setup Guide for Chat Application

This guide will help you set up the Real-Time Chat Application without Maven.

## Prerequisites

- **Java 17 or higher** - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
- **Windows, macOS, or Linux**

## Option 1: Using Maven (Recommended)

### Install Maven
1. Download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
2. Extract to a directory (e.g., `C:\Program Files\Apache\maven`)
3. Add Maven to your PATH environment variable
4. Verify installation: `mvn --version`

### Build with Maven
```bash
mvn clean package
```

## Option 2: Manual Setup (No Maven Required)

### Step 1: Create lib Directory
Create a `lib` directory in the project root:
```bash
mkdir lib
```

### Step 2: Download Dependencies
Download these JAR files to the `lib` directory:

#### Core Dependencies
- **Jackson Databind**: [jackson-databind-2.15.2.jar](https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar)
- **Jackson Core**: [jackson-core-2.15.2.jar](https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.15.2/jackson-core-2.15.2.jar)
- **Jackson Annotations**: [jackson-annotations-2.15.2.jar](https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.15.2/jackson-annotations-2.15.2.jar)

#### Database Dependencies
- **H2 Database**: [h2-2.2.224.jar](https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar)
- **MySQL Connector** (optional): [mysql-connector-java-8.0.33.jar](https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar)

#### Logging Dependencies
- **SLF4J API**: [slf4j-api-2.0.7.jar](https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.7/slf4j-api-2.0.7.jar)
- **Logback Classic**: [logback-classic-1.4.11.jar](https://repo1.maven.org/maven2/ch/qos/logback/logback-classic/1.4.11/logback-classic-1.4.11.jar)
- **Logback Core**: [logback-core-1.4.11.jar](https://repo1.maven.org/maven2/ch/qos/logback/logback-core/1.4.11/logback-core-1.4.11.jar)

### Step 3: Build the Project

#### Windows
```bash
build.bat
```

#### Linux/macOS
```bash
chmod +x build.sh
./build.sh
```

### Step 4: Run the Application

#### Start the Server
```bash
java -cp "target\classes;lib\*" com.chatapp.server.ChatServer
```

#### Start the Client
```bash
java -cp "target\classes;lib\*" com.chatapp.client.ChatClient
```

## Quick Start Scripts

### Windows
- **Build**: Double-click `build.bat`
- **Run Server**: Double-click `run-server.bat`
- **Run Client**: Double-click `run-client.bat`

### Linux/macOS
```bash
# Build
./build.sh

# Run server
./run-server.sh

# Run client
./run-client.sh
```

## Troubleshooting

### Common Issues

**"javac is not recognized"**
- Install Java JDK (not just JRE)
- Add Java to your PATH environment variable
- Verify with: `javac -version`

**"Class not found" errors**
- Ensure all JAR files are in the `lib` directory
- Check that the classpath includes all dependencies
- Verify the JAR files are not corrupted

**"Port already in use"**
- Check if another application is using port 8080
- Kill the process or change the port in `ChatServer.java`

**Database errors**
- Delete `chatdb.mv.db` file to reset the database
- Ensure write permissions in the project directory

### Verification Steps

1. **Check Java version**: `java -version` (should be 17 or higher)
2. **Check Java compiler**: `javac -version`
3. **Verify lib directory**: Should contain all required JAR files
4. **Test compilation**: Run the build script
5. **Test server**: Start server and check for startup messages
6. **Test client**: Start client and verify login dialog appears

## Alternative: Using an IDE

### IntelliJ IDEA
1. Open the project
2. Configure project SDK to Java 17
3. Add JAR files to project libraries
4. Run `ChatServer` and `ChatClient` main methods

### Eclipse
1. Import the project
2. Configure Java build path
3. Add external JAR files to classpath
4. Run the main classes

### VS Code
1. Install Java Extension Pack
2. Open the project
3. Configure Java runtime to version 17
4. Run main methods from the explorer

## Next Steps

After successful setup:
1. Start the server
2. Start one or more clients
3. Register/login with the application
4. Test real-time messaging
5. Try different features (emojis, private chat, etc.)

For more information, see the main [README.md](README.md) file.
