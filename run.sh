#!/bin/sh
# Compile and run (macOS / Linux). Needs JDK 11 or newer.
mkdir -p out
javac -d out $(find src -name "*.java") && java -cp out ui.Main
