#!/bin/bash

echo "=========================================="
echo "  Code Plagiarism Detector - Server"
echo "=========================================="
echo ""

# Check if compiled
if [ ! -f "PlagiarismDetectorServer.class" ]; then
    echo "✗ Classes not found. Running compilation first..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        exit 1
    fi
    echo ""
fi

echo "Starting server..."
echo ""

# Run the server
java -cp ".:lib/json-20230227.jar" PlagiarismDetectorServer
