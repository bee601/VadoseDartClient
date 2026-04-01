#!/bin/bash
set -e
GREEN='\033[0;32m'
CYAN='\033[0;36m'
RED='\033[0;31m'
NC='\033[0m'

echo ""
echo -e "${CYAN} ============================================"
echo -e "  Vadose&Dart Client Installer"
echo -e " ============================================${NC}"
echo ""

# Check Java
if ! command -v java &>/dev/null; then
    echo -e "${RED}[!] Java nicht gefunden!${NC}"
    echo "    Bitte installieren:"
    echo "    Ubuntu/Debian: sudo apt install openjdk-21-jdk"
    echo "    Arch:          sudo pacman -S jdk21-openjdk"
    echo "    macOS:         brew install openjdk@21"
    exit 1
fi
echo -e "${GREEN}[+] Java gefunden: $(java -version 2>&1 | head -1)${NC}"

# Check Maven
if ! command -v mvn &>/dev/null; then
    echo -e "${RED}[!] Maven nicht gefunden!${NC}"
    echo "    Ubuntu/Debian: sudo apt install maven"
    echo "    Arch:          sudo pacman -S maven"
    echo "    macOS:         brew install maven"
    exit 1
fi
echo -e "${GREEN}[+] Maven gefunden${NC}"

INSTALL_DIR="$HOME/.vadosedart-launcher"
mkdir -p "$INSTALL_DIR"

echo -e "${GREEN}[+] Kopiere Dateien nach $INSTALL_DIR${NC}"
cp -r "$(dirname "$0")/src" "$INSTALL_DIR/"
cp "$(dirname "$0")/pom.xml" "$INSTALL_DIR/"

echo -e "${GREEN}[+] Baue Launcher...${NC}"
cd "$INSTALL_DIR"
mvn package -q

echo -e "${GREEN}[+] Build erfolgreich!${NC}"

# Launcher script
cat > "$INSTALL_DIR/launch.sh" << 'LAUNCH'
#!/bin/bash
java -jar "$HOME/.vadosedart-launcher/target/VadoseDartClient.jar"
LAUNCH
chmod +x "$INSTALL_DIR/launch.sh"

# Desktop entry (Linux)
if [ -d "$HOME/.local/share/applications" ]; then
cat > "$HOME/.local/share/applications/vadosedart.desktop" << DESKTOP
[Desktop Entry]
Name=Vadose & Dart Client
Comment=Minecraft Launcher
Exec=$INSTALL_DIR/launch.sh
Terminal=false
Type=Application
Categories=Game;
DESKTOP
echo -e "${GREEN}[+] Desktop-Eintrag erstellt${NC}"
fi

echo ""
echo -e "${CYAN} ============================================"
echo -e "  Installation abgeschlossen!"
echo -e " ============================================${NC}"
echo ""
echo "  Starten mit: $INSTALL_DIR/launch.sh"
echo ""

"$INSTALL_DIR/launch.sh" &
