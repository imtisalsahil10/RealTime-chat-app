# Real-Time Chat Application with Push Notifications

A comprehensive Java-based real-time chat application featuring multi-user communication, push notifications, and a modern GUI built with Java Swing.

## 🚀 Features

### Core Features
- **Real-time messaging**: Instant message delivery using Java Sockets
- **Multi-user chat rooms**: Join different chat rooms (general, random, help, off-topic)
- **Push notifications**: Desktop notifications when new messages arrive and window is not focused
- **User authentication**: Login/register system with database persistence
- **Private messaging**: One-on-one private conversations
- **Modern GUI**: Clean, responsive interface built with Java Swing

### Advanced Features
- **Emoji support**: Built-in emoji picker with popular emojis
- **Message history**: Persistent message storage in H2 database
- **User status**: Online/offline status tracking
- **Room management**: Join/leave rooms with system notifications
- **File sharing**: Framework for file sharing (coming soon)
- **Multi-threading**: Concurrent client handling for scalability

## 🛠️ Technology Stack

- **Java 17**: Core application language
- **Java Sockets**: Real-time network communication
- **Java Swing**: Modern GUI framework
- **H2 Database**: Embedded database for data persistence
- **Jackson**: JSON serialization for message handling
- **SLF4J + Logback**: Comprehensive logging
- **Maven**: Build and dependency management

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Git (for cloning)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd rt-chat-app-with-java
```

### 2. Build the Application
```bash
mvn clean package
```

### 3. Start the Server
```bash
java -jar target/chat-server.jar
```
The server will start on port 8080.

### 4. Start the Client(s)
```bash
java -jar target/chat-client.jar
```
You can run multiple client instances to test multi-user functionality.

## 🎯 Usage Guide

### First Time Setup
1. **Start the server** first
2. **Launch the client** - you'll see a login dialog
3. **Register a new account** or use default credentials:
   - Username: `admin`, Password: `admin123`
   - Username: `guest`, Password: `guest123`

### Using the Chat Application
1. **Login/Register**: Enter your credentials in the login dialog
2. **Join a room**: Select a chat room from the dropdown (general, random, help, off-topic)
3. **Send messages**: Type in the message field and press Enter or click Send
4. **Use emojis**: Click the emoji button (😀) to insert emojis
5. **Private chat**: Select a user from the online users list and click "Private Chat"
6. **Notifications**: When the window is not focused, you'll receive push notifications for new messages

### Features in Action
- **Real-time messaging**: Messages appear instantly for all users in the same room
- **User join/leave notifications**: See when users join or leave the room
- **Push notifications**: Desktop notifications appear when you're not focused on the chat window
- **Message history**: Previous messages are loaded when joining a room

## 🏗️ Architecture

### Server Architecture
```
ChatServer
├── ClientHandler (per client)
├── DatabaseService (data persistence)
├── ChatRoom (room management)
└── Message broadcasting
```

### Client Architecture
```
ChatClient
├── ChatGUI (user interface)
├── LoginDialog (authentication)
├── NotificationService (push notifications)
└── Network communication
```

### Data Flow
1. **Client connects** to server via TCP socket
2. **Authentication** via login dialog
3. **Join room** and receive recent messages
4. **Real-time messaging** with JSON serialization
5. **Message persistence** in H2 database
6. **Push notifications** for unfocused windows

## 📁 Project Structure

```
src/main/java/com/chatapp/
├── client/
│   ├── ChatClient.java          # Main client application
│   ├── ChatGUI.java             # Main GUI interface
│   ├── LoginDialog.java         # Authentication dialog
│   └── NotificationService.java # Push notification service
├── server/
│   ├── ChatServer.java          # Main server application
│   └── ClientHandler.java       # Individual client handler
├── model/
│   ├── User.java                # User entity
│   ├── Message.java             # Message entity
│   └── ChatRoom.java            # Chat room entity
└── service/
    └── DatabaseService.java     # Database operations
```

## 🔧 Configuration

### Server Configuration
- **Port**: 8080 (configurable in `ChatServer.java`)
- **Max clients**: 100 (configurable)
- **Database**: H2 embedded database

### Client Configuration
- **Server host**: localhost (configurable in `ChatClient.java`)
- **Server port**: 8080 (configurable)
- **Notification duration**: 5 seconds (configurable in `NotificationService.java`)

## 🧪 Testing

### Manual Testing
1. **Start server**: Run `java -jar target/chat-server.jar`
2. **Start multiple clients**: Run `java -jar target/chat-client.jar` multiple times
3. **Test features**:
   - Send messages between clients
   - Join different rooms
   - Test private messaging
   - Verify push notifications (minimize chat window)
   - Test emoji insertion

### Default Test Users
- **admin/admin123**: Administrator account
- **guest/guest123**: Guest account

## 🚀 Deployment

### Production Deployment
1. **Database**: Consider using MySQL/PostgreSQL instead of H2
2. **Security**: Implement password hashing (BCrypt)
3. **SSL/TLS**: Add encryption for secure communication
4. **Load balancing**: Use multiple server instances
5. **Monitoring**: Add health checks and metrics

### Docker Deployment (Future)
```dockerfile
# Example Dockerfile (to be implemented)
FROM openjdk:17-jre-slim
COPY target/chat-server.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

## 🔮 Future Enhancements

### Planned Features
- **File sharing**: Upload and share files
- **Voice messages**: Audio message support
- **Video calls**: WebRTC integration
- **Message encryption**: End-to-end encryption
- **Mobile app**: Android/iOS clients
- **Web interface**: Web-based client using WebSockets

### Technical Improvements
- **WebSocket support**: Replace raw sockets with WebSockets
- **REST API**: Add REST endpoints for web clients
- **Microservices**: Split into separate services
- **Message queuing**: Use RabbitMQ/Kafka for scalability
- **Caching**: Redis for session management

## 🐛 Troubleshooting

### Common Issues

**Server won't start**
- Check if port 8080 is available
- Ensure Java 17+ is installed
- Check database file permissions

**Client can't connect**
- Verify server is running
- Check firewall settings
- Ensure correct host/port configuration

**Database errors**
- Delete `chatdb.mv.db` file to reset database
- Check disk space
- Verify H2 database permissions

### Logs
- **Server logs**: Check console output for server errors
- **Client logs**: Check console output for client errors
- **Database logs**: Embedded in application logs

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the code comments for implementation details

---

**Happy Chatting! 🎉**
