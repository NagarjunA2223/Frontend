@echo off
echo Starting PhysioTrack AI Website Server...
start "" "http://localhost:8000"
py -m http.server 8000
if %ERRORLEVEL% NEQ 0 (
    echo Python 'py' command failed, trying 'python'...
    python -m http.server 8000
)
pause
