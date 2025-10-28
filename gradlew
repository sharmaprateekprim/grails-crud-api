#!/bin/sh

# Simple Gradle wrapper for Java 8
GRADLE_APP_NAME="Gradle"
GRADLE_WRAPPER_JAR="gradle/wrapper/gradle-wrapper.jar"

# Find Java
if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

# Check if Java is available
if ! command -v "$JAVACMD" >/dev/null 2>&1; then
    echo "Error: Java not found. Please install Java."
    exit 1
fi

# Check if wrapper jar exists
if [ ! -f "$GRADLE_WRAPPER_JAR" ]; then
    echo "Error: Gradle wrapper jar not found at $GRADLE_WRAPPER_JAR"
    exit 1
fi

# Execute Gradle with Java 8 compatibility
exec "$JAVACMD" -cp "$GRADLE_WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
