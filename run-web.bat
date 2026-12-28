@echo off
setlocal

if not exist bin\com\vetclinic\WebMain.class (
    echo Project not compiled yet. Running compile.bat first...
    call compile.bat
    if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
)

java -cp "bin;lib/*" com.vetclinic.WebMain %*
