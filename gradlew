#!/bin/sh
# Lanzador simplificado del Gradle Wrapper para Money Explorer.
# El JAR oficial (gradle/wrapper/gradle-wrapper.jar) se regenera en CI con:
#   gradle wrapper --gradle-version 8.9
set -e
APP_HOME=$(cd "$(dirname "$0")" >/dev/null && pwd)
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD=java
fi

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "ERROR: no se encuentra gradle/wrapper/gradle-wrapper.jar" >&2
    echo "Genera el wrapper con:  gradle wrapper --gradle-version 8.9" >&2
    exit 1
fi

exec "$JAVACMD" -Xmx64m -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
