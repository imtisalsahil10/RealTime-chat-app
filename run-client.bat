@echo off
echo Starting Chat Client...
echo.
echo Make sure you have built the project first with: mvn clean package
echo and the server is running.
echo.
java -jar target/chat-client.jar
pause
