@rem Lanzador simplificado del Gradle Wrapper para Money Explorer.
@rem El JAR oficial se regenera con: gradle wrapper --gradle-version 8.9
@if "%DEBUG%"=="" @echo off
setlocal
set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_HOME=%DIRNAME%
set WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar

if defined JAVA_HOME (set JAVACMD=%JAVA_HOME%\bin\java.exe) else (set JAVACMD=java.exe)

if not exist "%WRAPPER_JAR%" (
  echo ERROR: no se encuentra gradle\wrapper\gradle-wrapper.jar
  echo Genera el wrapper con: gradle wrapper --gradle-version 8.9
  exit /b 1
)

"%JAVACMD%" -Xmx64m -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
endlocal
