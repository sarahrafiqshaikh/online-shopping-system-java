#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build
javac -encoding UTF-8 --release 17 -d build src/*.java tests/*.java
cp src/style.css build/
java -cp build ShopTest
exec java -cp build Main
