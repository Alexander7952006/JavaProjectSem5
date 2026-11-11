@echo off
rem Builds and tests the project from an ASCII-only path (C:\student-build)
rem using a Maven repository in C:\m2repo. Needed when the project lives in
rem a folder with non-latin characters in its path (JaCoCo agent fails there).
set DST=C:\student-build
robocopy "%~dp0." "%DST%" /MIR /XD target .git /NFL /NDL /NJH /NJS /NP >nul
if errorlevel 8 (
  echo Copy failed
  pause
  exit /b 1
)
cd /d "%DST%"
call mvnw.cmd clean verify "-Dmaven.repo.local=C:\m2repo"
if exist "target\site\jacoco\index.html" start "" "target\site\jacoco\index.html"
pause
