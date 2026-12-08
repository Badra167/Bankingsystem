#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 --add-modules jdk.httpserver -encoding UTF-8 -d out src/main/java/banking/*.java
exec java --add-modules jdk.httpserver -cp out banking.BankingApplication "$@"
