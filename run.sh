#!/bin/sh
# Starts the application. An optional argument is the save file to open.
cd "$(dirname "$0")"
[ -f dist/Blackjack.jar ] || sh build.sh || exit 1
java -jar dist/Blackjack.jar "$@"
