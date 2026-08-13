@echo off
setlocal
set ROOT=%~dp0
set JAVA_HOME=%ROOT%.tools\jdk-21.0.6+7
set MAVEN_HOME=%ROOT%.tools\apache-maven-3.9.9
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

if "%1"=="test" (
  cd /d "%ROOT%backend"
  mvn test
  exit /b %ERRORLEVEL%
)

if "%1"=="frontend" (
  cd /d "%ROOT%frontend"
  npm run dev
  exit /b %ERRORLEVEL%
)

cd /d "%ROOT%backend"
mvn spring-boot:run
