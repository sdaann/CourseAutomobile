#!/bin/sh
# Compile le code et les tests puis lance JUnit 5 (lanceur installé par : sudo apt install junit5).
# Code de sortie non nul si un test échoue -> le stage Tests de Jenkins passe au rouge.
# Rapports XML dans build/test-results (lus par l'étape junit du Jenkinsfile).
set -e
JUNIT=/usr/share/java/junit-platform-console-standalone.jar

rm -rf build/classes build/test-classes build/test-results
javac -d build/classes $(find src/main -name "*.java")
javac -d build/test-classes -cp build/classes:$JUNIT $(find src/test -name "*.java")
java -jar $JUNIT \
     --disable-banner \
     --class-path build/classes:build/test-classes \
     --scan-class-path \
     --reports-dir build/test-results
