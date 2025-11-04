@echo off
echo 🎬 Checking FFmpeg Installation on Windows...
echo.

REM Check if FFmpeg is in PATH
where ffmpeg >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ FFmpeg found in PATH
    ffmpeg -version | findstr "ffmpeg version"
) else (
    echo ❌ FFmpeg not found in PATH
    echo.
    echo 📥 To install FFmpeg on Windows:
    echo 1. Download from: https://ffmpeg.org/download.html#build-windows
    echo 2. Extract to C:\ffmpeg
    echo 3. Add C:\ffmpeg\bin to your PATH environment variable
    echo 4. Restart your terminal/IDE
    echo.
    echo Alternative: Use Chocolatey
    echo   choco install ffmpeg
    echo.
    echo Alternative: Use Scoop
    echo   scoop install ffmpeg
    goto :end
)

echo.

REM Check if FFprobe is available
where ffprobe >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ FFprobe found in PATH
    ffprobe -version | findstr "ffprobe version"
) else (
    echo ❌ FFprobe not found in PATH
    echo FFprobe should come with FFmpeg installation
)

echo.

REM Test FFmpeg with a simple command
echo 🧪 Testing FFmpeg functionality...
ffmpeg -f lavfi -i testsrc=duration=1:size=320x240:rate=1 -t 1 test_output.mp4 -y >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ FFmpeg test successful
    del test_output.mp4 >nul 2>&1
) else (
    echo ❌ FFmpeg test failed
)

echo.
echo 🎯 FFmpeg check completed!

:end
pause
