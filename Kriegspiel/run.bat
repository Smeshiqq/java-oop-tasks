@echo off
rem Сборка и запуск демонстрации боя. Нужен JDK 17+.
cd /d "%~dp0"
chcp 65001 > nul

set "JDK=%USERPROFILE%\.jdks\openjdk-25"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"

if exist out rmdir /s /q out
mkdir out

"%JDK%\bin\javac.exe" -encoding UTF-8 -d out src\kriegspiel\*.java
if errorlevel 1 (
    echo Ошибка компиляции
    exit /b 1
)

"%JDK%\bin\java.exe" -Dstdout.encoding=UTF-8 -cp out kriegspiel.Main
exit /b %errorlevel%
