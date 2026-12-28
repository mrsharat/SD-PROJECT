@echo off
setlocal enabledelayedexpansion

echo Compiling Veterinary Clinic Management System...
if not exist bin mkdir bin

set "SOURCES="
for /R src %%f in (*.java) do (
    set "SOURCES=!SOURCES! "%%f""
)

javac -encoding UTF-8 -d bin -cp "lib/*" !SOURCES!
if %ERRORLEVEL% NEQ 0 (
    echo Compilation FAILED.
    exit /b %ERRORLEVEL%
)

echo Compilation SUCCESSFUL. Class files generated in bin\.
exit /b 0
