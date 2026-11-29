@echo off
REM Compile and run (Windows). Needs JDK 11 or newer.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 goto end
java -cp out ui.Main
:end
del sources.txt
