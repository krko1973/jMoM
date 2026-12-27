#!/bin/sh
# Dodaje jMoM do menu aplikacji bieżącego użytkownika: ikona i wpis w ~/.local/share. Można uruchamiać wielokrotnie.
# Po przeniesieniu folderu gry trzeba uruchomić ponownie.
set -e
cd "$(dirname "$0")"
wpisy="$HOME/.local/share/applications"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/ikona src/jmom/ui/AppIcon.java
java -Djava.awt.headless=true -cp build/ikona jmom.ui.AppIcon "$HOME/.local/share/icons/hicolor"
mkdir -p "$wpisy"
cat > "$wpisy/jmom.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=jMoM
Comment=Samotna wyspa: gra strategiczna
Exec="$PWD/uruchom.sh"
Icon=jmom
Terminal=false
Categories=Game;StrategyGame;
StartupWMClass=jmom-ui-Main
EOF
echo "jMoM jest w menu aplikacji."
