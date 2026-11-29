#!/bin/sh
# Compile and run the tests (macOS / Linux).
mkdir -p out
javac -d out $(find src -name "*.java") && java -cp out tests.AppTests
