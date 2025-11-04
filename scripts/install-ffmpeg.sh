#!/bin/bash

# FFmpeg Installation Script for Video Processing
# Supports Ubuntu/Debian and CentOS/RHEL

echo "🎬 Installing FFmpeg for Video Processing..."

# Detect OS
if [ -f /etc/os-release ]; then
    . /etc/os-release
    OS=$NAME
    VER=$VERSION_ID
elif type lsb_release >/dev/null 2>&1; then
    OS=$(lsb_release -si)
    VER=$(lsb_release -sr)
else
    OS=$(uname -s)
    VER=$(uname -r)
fi

echo "Detected OS: $OS $VER"

# Install FFmpeg based on OS
case $OS in
    "Ubuntu"*|"Debian"*)
        echo "📦 Installing FFmpeg on Ubuntu/Debian..."
        sudo apt update
        sudo apt install -y ffmpeg
        ;;
    "CentOS"*|"Red Hat"*|"Rocky"*|"AlmaLinux"*)
        echo "📦 Installing FFmpeg on CentOS/RHEL..."
        sudo yum install -y epel-release
        sudo yum install -y ffmpeg
        ;;
    "Amazon Linux"*)
        echo "📦 Installing FFmpeg on Amazon Linux..."
        sudo amazon-linux-extras install epel -y
        sudo yum install -y ffmpeg
        ;;
    *)
        echo "❌ Unsupported OS: $OS"
        echo "Please install FFmpeg manually:"
        echo "  - Ubuntu/Debian: sudo apt install ffmpeg"
        echo "  - CentOS/RHEL: sudo yum install epel-release && sudo yum install ffmpeg"
        exit 1
        ;;
esac

# Verify installation
echo "🔍 Verifying FFmpeg installation..."

if command -v ffmpeg &> /dev/null; then
    echo "✅ FFmpeg installed successfully!"
    ffmpeg -version | head -1
else
    echo "❌ FFmpeg installation failed!"
    exit 1
fi

if command -v ffprobe &> /dev/null; then
    echo "✅ FFprobe installed successfully!"
    ffprobe -version | head -1
else
    echo "❌ FFprobe installation failed!"
    exit 1
fi

# Check paths and update application.properties if needed
FFMPEG_PATH=$(which ffmpeg)
FFPROBE_PATH=$(which ffprobe)

echo "📍 FFmpeg path: $FFMPEG_PATH"
echo "📍 FFprobe path: $FFPROBE_PATH"

# Create temp directory for video processing
TEMP_DIR="/tmp/video-processing"
if [ ! -d "$TEMP_DIR" ]; then
    sudo mkdir -p "$TEMP_DIR"
    sudo chmod 755 "$TEMP_DIR"
    echo "📁 Created temp directory: $TEMP_DIR"
fi

echo ""
echo "🎯 Installation Complete!"
echo ""
echo "📝 Update your application.properties with these paths:"
echo "video.processing.ffmpeg-path=$FFMPEG_PATH"
echo "video.processing.ffprobe-path=$FFPROBE_PATH"
echo "video.processing.temp-dir=$TEMP_DIR"
echo ""
echo "🚀 You can now use video compression features!"
