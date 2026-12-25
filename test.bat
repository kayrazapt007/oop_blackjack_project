@echo off
rem Builds everything, runs all tests and writes docs\test-results.md.
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
mkdir out\test
javac --release 17 -encoding UTF-8 -cp out\main -d out\test test\blackjack\test\*.java test\blackjack\gui\*.java || exit /b 1
java -cp out\main;out\test blackjack.test.TestRunner docs\test-results.md
