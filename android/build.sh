#!/bin/sh
# Needs: aapt, dalvik-exchange, zipalign, apksigner, a JDK and android.jar (Ubuntu packages work).
# Usage: KEYSTORE=key.jks KEYPASS=... ./build.sh output.apk
set -e
cd "$(dirname "$0")"
JAR="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
OUT="$(realpath -m "${1:-AnubidyaBioKit.apk}")"
rm -rf build && mkdir -p build/classes assets
cp ../docs/index.html assets/index.html
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d build/classes $(find src -name '*.java')
dalvik-exchange --dex --min-sdk-version=24 --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$JAR" -F build/unaligned.apk
(cd build && aapt add unaligned.apk classes.dex >/dev/null)
zipalign -f 4 build/unaligned.apk build/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --key-pass env:KEYPASS --out "$OUT" build/aligned.apk
rm -f "$OUT.idsig"
apksigner verify "$OUT" && echo "Built $OUT"
