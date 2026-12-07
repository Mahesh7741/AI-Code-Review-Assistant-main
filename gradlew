#!/usr/bin/env sh
# Gradle startup script for UN*X
APP_HOME=$(dirname "$(readlink -f "$0")" 2>/dev/null || dirname "$(python -c "import os; print(os.path.realpath('$0'))")" 2>/dev/null || dirname "$0")
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
exec java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
