@echo off
rem Starts the application. An optional argument is the save file to open.
cd /d "%~dp0"
if not exist dist\Blackjack.jar call "%~dp0build.bat" || exit /b 1
java -jar dist\Blackjack.jar %*
