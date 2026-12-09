#!/bin/sh
# Compile le code et les tests puis lance JUnit 5 (comme dans le cours Jenkins).
# Rapports XML dans build/test-results (lus par l'étape junit de Jenkins).
set -e
JUNIT=/usr/share/java/junit-platform-console-standalone.jar

rm -rf build/classes build/test-classes build/test-results
javac -d build/classes $(find src/main -name "*.java")
javac -d build/test-classes -cp build/classes:$JUNIT $(find src/test -name "*.java")
java -jar $JUNIT execute \
     --class-path build/classes:build/test-classes \
     --scan-class-path \
     --reports-dir build/test-results
