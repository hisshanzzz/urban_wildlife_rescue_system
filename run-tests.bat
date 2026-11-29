@echo off
REM Compile and run the tests (Windows).
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 goto end
java -cp out tests.AppTests
:end
del sources.txt
