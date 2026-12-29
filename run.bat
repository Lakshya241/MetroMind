@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
javac --release 11 -encoding UTF-8 -d bin *.java
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp bin Main %*
exit /b %errorlevel%
