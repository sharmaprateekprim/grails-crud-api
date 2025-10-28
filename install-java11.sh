#!/bin/bash

echo "☕ Installing Java 11"
echo "===================="

# Check if Homebrew is installed
if ! command -v brew &> /dev/null; then
    echo "❌ Homebrew not found. Installing Homebrew first..."
    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
fi

echo "📦 Installing OpenJDK 11..."
brew install openjdk@11

echo "🔧 Setting up Java 11..."
echo 'export JAVA_HOME=/usr/local/opt/openjdk@11' >> ~/.zshrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc

# Also set for current session
export JAVA_HOME=/usr/local/opt/openjdk@11
export PATH=$JAVA_HOME/bin:$PATH

echo "✅ Java 11 installed!"
echo "📋 Current Java version:"
java -version

echo ""
echo "🚀 Now you can run the application:"
echo "   cd /Users/prateeksharma/grails-crud-api"
echo "   ./simple-start.sh"
