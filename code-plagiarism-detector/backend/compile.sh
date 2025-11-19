#!/bin/bash

echo "=========================================="
echo "  Code Plagiarism Detector - Compilation"
echo "=========================================="

# Create lib directory if it doesn't exist
mkdir -p lib

# Download JSON library if not present
if [ ! -f "lib/json-20230227.jar" ]; then
    echo "Downloading JSON library..."
    curl -L -o lib/json-20230227.jar https://repo1.maven.org/maven2/org/json/json/20230227/json-20230227.jar

    if [ $? -eq 0 ]; then
        echo "✓ JSON library downloaded successfully"
    else
        echo "✗ Failed to download JSON library"
        echo "Trying alternative download method..."
        wget -O lib/json-20230227.jar https://repo1.maven.org/maven2/org/json/json/20230227/json-20230227.jar

        if [ $? -ne 0 ]; then
            echo "✗ Failed to download. Please download manually from:"
            echo "  https://repo1.maven.org/maven2/org/json/json/20230227/json-20230227.jar"
            echo "  Place it in the lib/ directory"
            exit 1
        fi
    fi
else
    echo "✓ JSON library already exists"
fi

echo ""
echo "Compiling Java files..."

# Compile all Java files
javac -cp ".:lib/json-20230227.jar" *.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    echo ""
    echo "Run './run.sh' to start the server"
else
    echo "✗ Compilation failed!"
    exit 1
fi

echo "=========================================="
