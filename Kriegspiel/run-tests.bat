@echo off
rem Сборка и запуск тестов модели боя. Нужен JDK 17+.
cd /d "%~dp0"
chcp 65001 > nul

set "JDK=%USERPROFILE%\.jdks\openjdk-25"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"

if exist out-test rmdir /s /q out-test
mkdir out-test

"%JDK%\bin\javac.exe" -encoding UTF-8 -d out-test src\kriegspiel\*.java test\kriegspiel\*.java
if errorlevel 1 (
    echo Ошибка компиляции
    exit /b 1
)

"%JDK%\bin\java.exe" -Dstdout.encoding=UTF-8 -cp out-test kriegspiel.KriegspielTest
exit /b %errorlevel%
