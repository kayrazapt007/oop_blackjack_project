#!/bin/sh
# Compiles the application and creates dist/Blackjack.jar. Needs a JDK, version 17 or newer.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out/main dist
javac --release 17 -encoding UTF-8 -d out/main src/blackjack/*.java src/blackjack/*/*.java
java -m jdk.jartool/sun.tools.jar.Main --create --file dist/Blackjack.jar --main-class blackjack.Main -C out/main .
echo "Created dist/Blackjack.jar"
