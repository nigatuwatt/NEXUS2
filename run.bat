@echo off
setlocal
set ROOT=%~dp0
set OUT=%ROOT%out
set LIB=%ROOT%lib
set GSON=%LIB%\gson-2.11.0.jar
set JAVAFX_HOME=%JAVAFX_HOME%
if "%JAVAFX_HOME%"=="" set JAVAFX_HOME=%LIB%\javafx-sdk-11
set JAVAFX_LIB=%JAVAFX_HOME%\lib
if not exist "%OUT%\com\nexus\Main.class" (
    echo Not compiled. Run: compile.ps1
    exit /b 1
)
if defined JAVA_HOME (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_CMD=java"
)
"%JAVA_CMD%" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.web -cp "%OUT%;%GSON%" com.nexus.Main
endlocal
