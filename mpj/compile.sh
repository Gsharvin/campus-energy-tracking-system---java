#!/bin/bash

echo "[CEIS] Compiling project..."

mkdir -p out

javac -d out -cp "lib/*" src/main/Main.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed."
    exit 1
fi

echo "[SUCCESS] Compilation done."
