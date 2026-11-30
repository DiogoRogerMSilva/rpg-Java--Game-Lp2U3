#!/bin/sh
# Compila o jogo e os testes. Requer JDK 11+.
set -e
mkdir -p out out-test
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out-test test/rpg/TestesDeRegras.java
echo "Compilado em ./out"
