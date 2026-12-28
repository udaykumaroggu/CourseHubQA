@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>&1
if not errorlevel 1 (
  call mvn clean verify
  exit /b
)
if exist "%USERPROFILE%\maven\apache-maven-3.9.9\bin\mvn.cmd" (
  call "%USERPROFILE%\maven\apache-maven-3.9.9\bin\mvn.cmd" clean verify
  exit /b
)
echo Maven not found. See README.md.
exit /b 1
