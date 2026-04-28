#!/bin/bash

echo ""
echo "[CEIS] Starting Campus Energy Intelligence System..."
echo ""

if [ ! -d "out" ]; then
    echo "[INFO] /out/ folder not found. Running compile first..."
    sh compile.sh
    if [ $? -ne 0 ]; then
        exit 1
    fi
fi

CP="out:lib/*"

java -cp "$CP" main.Main

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Application exited with error."
fi

