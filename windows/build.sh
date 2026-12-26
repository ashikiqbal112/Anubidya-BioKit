#!/bin/sh
# Needs Go and mingw-w64 binutils. Usage: ./build.sh output.exe
set -e
cd "$(dirname "$0")"
OUT="$(realpath -m "${1:-AnubidyaBioKit.exe}")"
cp ../docs/index.html index.html
x86_64-w64-mingw32-windres app.rc -O coff -o app_windows_amd64.syso
GOOS=windows GOARCH=amd64 CGO_ENABLED=0 go build -trimpath -ldflags "-H windowsgui -s -w" -o "$OUT" .
echo "Built $OUT"
