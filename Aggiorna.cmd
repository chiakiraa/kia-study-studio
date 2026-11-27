@echo off
cd /d "%~dp0"
echo Chiudi l'app prima di sincronizzare. I progressi vengono conservati.
powershell.exe -NoProfile -File "%~dp0Sincronizza.ps1"
if errorlevel 1 pause
