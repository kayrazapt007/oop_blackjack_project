#!/bin/sh
# Builds everything, runs all tests and writes docs/test-results.md.
set -e
cd "$(dirname "$0")"
sh build.sh
mkdir -p out/test
javac --release 17 -encoding UTF-8 -cp out/main -d out/test test/blackjack/*/*.java
# Java separates class path entries with ; on Windows (Git Bash) and with : on other systems.
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEPARATOR=";" ;;
    *) SEPARATOR=":" ;;
esac
java -cp "out/main${SEPARATOR}out/test" blackjack.test.TestRunner docs/test-results.md
