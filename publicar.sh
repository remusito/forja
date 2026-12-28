#!/bin/bash
# Publica la versión actual (versionName de app/build.gradle.kts) en GitHub Releases.
# Las apps instaladas la detectan y ofrecen actualizar.
# Uso: ./publicar.sh "Novedades de esta versión"
set -euo pipefail
cd "$(dirname "$0")"
NOTAS="${1:?Uso: ./publicar.sh \"Novedades\"}"
V=$(grep -oP 'versionName = "\K[^"]+' app/build.gradle.kts)
[ -f firma.properties ] || { echo "Falta firma.properties (copia de ~/Documents/Forja-firma)"; exit 1; }
if gh release view "v$V" --repo remusito/forja >/dev/null 2>&1; then
  echo "La versión $V ya está publicada: sube versionCode y versionName antes."; exit 1
fi
JAVA_HOME=~/.local/opt/jdk-21 ./gradlew --offline -q assembleRelease
cp app/build/outputs/apk/release/app-release.apk "Forja-$V.apk"
git add -A && git commit -qm "Forja $V" || true
git push -q origin HEAD
gh release create "v$V" "Forja-$V.apk" --repo remusito/forja --title "Forja $V" --notes "$NOTAS"
rm "Forja-$V.apk"
echo "Publicada Forja $V"
