#!/bin/bash

# HapticType PDF Creation Script
# Converts user guides to PDF format

echo "📄 HapticType PDF Creation Tool"
echo "================================"

# Check for required tools
if ! command -v pandoc &> /dev/null; then
    echo "❌ Pandoc not found. Installing..."
    
    # Try to install based on OS
    if [[ "$OSTYPE" == "darwin"* ]]; then
        echo "macOS detected. You can install Pandoc with:"
        echo "  brew install pandoc"
    elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
        echo "Linux detected. You can install Pandoc with:"
        echo "  sudo apt-get install pandoc  # Debian/Ubuntu"
        echo "  sudo yum install pandoc      # RHEL/CentOS"
    else
        echo "Please install Pandoc from: https://pandoc.org/installing.html"
    fi
    exit 1
fi

if ! command -v wkhtmltopdf &> /dev/null; then
    echo "⚠️  wkhtmltopdf not found. Using basic PDF conversion..."
    USE_WKHTMLTOPDF=false
else
    USE_WKHTMLTOPDF=true
fi

# Create output directory
mkdir -p pdf_output

echo ""
echo "📋 Available Guides:"
echo "1. User Manual (Complete)"
echo "2. Setup Guide (Step-by-Step)"
echo "3. Quick Start Guide"
echo "4. Cheat Sheet"
echo "5. Printable User Guide"
echo "6. All Guides"
echo ""

read -p "Select guide number (1-6): " choice

case $choice in
    1)
        INPUT="USER_MANUAL.md"
        OUTPUT="HapticType_User_Manual.pdf"
        ;;
    2)
        INPUT="SETUP_GUIDE.md"
        OUTPUT="HapticType_Setup_Guide.pdf"
        ;;
    3)
        INPUT="QUICKSTART.md"
        OUTPUT="HapticType_Quick_Start.pdf"
        ;;
    4)
        INPUT="CHEAT_SHEET.md"
        OUTPUT="HapticType_Cheat_Sheet.pdf"
        ;;
    5)
        INPUT="USER_GUIDE_PRINTABLE.md"
        OUTPUT="HapticType_Printable_Guide.pdf"
        ;;
    6)
        echo "📦 Creating all PDF guides..."
        FILES=("USER_MANUAL.md" "SETUP_GUIDE.md" "QUICKSTART.md" "CHEAT_SHEET.md" "USER_GUIDE_PRINTABLE.md")
        for file in "${FILES[@]}"; do
            if [ -f "$file" ]; then
                output_name=$(echo "$file" | sed 's/.md$/.pdf/' | sed 's/_/ /g')
                echo "  Creating: $output_name"
                pandoc "$file" -o "pdf_output/${output_name}" --pdf-engine=wkhtmltopdf
            fi
        done
        echo "✅ All PDFs created in pdf_output/ folder"
        exit 0
        ;;
    *)
        echo "❌ Invalid choice"
        exit 1
        ;;
esac

if [ ! -f "$INPUT" ]; then
    echo "❌ File not found: $INPUT"
    exit 1
fi

echo ""
echo "🔄 Converting $INPUT to PDF..."

if [ "$USE_WKHTMLTOPDF" = true ]; then
    pandoc "$INPUT" -o "pdf_output/$OUTPUT" --pdf-engine=wkhtmltopdf
else
    pandoc "$INPUT" -o "pdf_output/$OUTPUT" --pdf-engine=xelatex
fi

if [ $? -eq 0 ]; then
    echo "✅ PDF created successfully: pdf_output/$OUTPUT"
    echo ""
    echo "📁 Location: $(pwd)/pdf_output/$OUTPUT"
    echo ""
    echo "📤 You can now:"
    echo "   • Print the PDF"
    echo "   • Share it with others"
    echo "   • Save it for offline reference"
else
    echo "❌ PDF creation failed"
    exit 1
fi