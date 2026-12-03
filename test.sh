#!/bin/sh
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out -sourcepath src test/overcooked/GameTests.java && java -Dstdout.encoding=UTF-8 -cp out overcooked.GameTests
