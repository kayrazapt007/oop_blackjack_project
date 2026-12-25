@echo off
rem Compiles the application and creates dist\Blackjack.jar. Needs a JDK, version 17 or newer.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out\main
if not exist dist mkdir dist
javac --release 17 -encoding UTF-8 -d out\main src\blackjack\*.java src\blackjack\model\*.java src\blackjack\logic\*.java src\blackjack\io\*.java src\blackjack\gui\*.java || exit /b 1
rem The jar tool is started through java, because some JDK installers do not add it to the PATH.
java -m jdk.jartool/sun.tools.jar.Main --create --file dist\Blackjack.jar --main-class blackjack.Main -C out\main . || exit /b 1
echo Created dist\Blackjack.jar
