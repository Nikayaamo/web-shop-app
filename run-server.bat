@echo off
REM Run server (Windows batch)
SET JAR=target\Furniture-0.0.1-SNAPSHOT.jar
IF NOT EXIST "%JAR%" (
  echo JAR not found: %JAR%
  echo Build project first: mvnw.cmd package -DskipTests
  pause
  exit /b 1
)

@echo Starting Furniture server...
java -jar "%JAR%"
