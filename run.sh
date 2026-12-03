#!/bin/bash
# Alternatif tanpa VS Code (macOS / Linux).
# Pakai:  FX=/path/ke/javafx-sdk-27/lib ./run.sh [kelas]   (default: App, atau database.SeedData)
set -e
cd "$(dirname "$0")"
: "${FX:?Set dulu variabel FX, mis. FX=/Users/nama/javafx-sdk-27/lib ./run.sh}"
MAIN="${1:-App}"
MODS="javafx.controls,javafx.fxml,javafx.web"
rm -rf out && mkdir out
javac --module-path "$FX" --add-modules $MODS -cp "lib/*" -d out $(find src/main/java -name "*.java")
cp -r src/main/resources/* out/
java --module-path "$FX" --add-modules $MODS \
     --enable-native-access=javafx.graphics --enable-native-access=javafx.web \
     -cp "out:lib/*" "$MAIN"
