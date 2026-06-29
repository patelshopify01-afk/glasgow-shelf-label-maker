@rem Gradle startup script for Windows.
@rem Requires gradle\wrapper\gradle-wrapper.jar. If missing, run:
@rem     gradle wrapper --gradle-version 8.9
@rem or open the project in Android Studio, which provisions Gradle for you.
@if "%DEBUG%"=="" @echo off
setlocal

set DIRNAME=%~dp0
set APP_HOME=%DIRNAME%
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar

if defined JAVA_HOME (
    set JAVACMD=%JAVA_HOME%\bin\java.exe
) else (
    set JAVACMD=java.exe
)

if not exist "%CLASSPATH%" (
    echo gradle-wrapper.jar not found at %CLASSPATH%
    echo Run "gradle wrapper --gradle-version 8.9" once, or open in Android Studio.
    exit /b 1
)

"%JAVACMD%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
endlocal
