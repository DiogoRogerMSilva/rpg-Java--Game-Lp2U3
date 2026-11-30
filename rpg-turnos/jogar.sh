#!/bin/sh
# Executa o jogo (dados salvos na pasta ./dados).
java -Dstdout.encoding=UTF-8 -cp out rpg.Main "$@"
