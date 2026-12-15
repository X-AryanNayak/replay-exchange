@echo off
setlocal
cd /d "%~dp0.."
python "%~dp0workspace.py" cleanup %*
set "RESULT=%ERRORLEVEL%"
echo Press any key to close this window...
pause >nul
exit /b %RESULT%
