@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 --add-modules jdk.httpserver -encoding UTF-8 -d out src\main\java\banking\*.java
if errorlevel 1 exit /b 1
java --add-modules jdk.httpserver -cp out banking.BankingApplication %*
