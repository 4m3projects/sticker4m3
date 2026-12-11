#!/usr/bin/env bash
# Build the signed Sticker4M3 catalog app. SDK and release key are supplied separately.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_PLATFORM:?}" "${ANDROID_BUILD_TOOLS:?}" "${ECJ_JAR:?}" "${ANDROID_SIGNING_KEY:?}" "${ANDROID_SIGNING_PASSWORD_FILE:?}"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
tools="$ANDROID_BUILD_TOOLS"; android="$ANDROID_PLATFORM/android.jar"
mkdir -p out "$tmp"/{gen,classes,dex}
"$tools/aapt2" compile --dir res -o "$tmp/res.zip"
"$tools/aapt2" link -I "$android" -A "${STICKER_ASSETS:-assets}" -0 webp -0 png -0 json --manifest AndroidManifest.xml --java "$tmp/gen" -o "$tmp/res.apk" "$tmp/res.zip"
mapfile -t sources < <(find src "$tmp/gen" -type f -name '*.java' -print | sort)
java -jar "$ECJ_JAR" -1.8 -nowarn -classpath "$android" -d "$tmp/classes" "${sources[@]}"
(cd "$tmp/classes" && zip -qr "$tmp/classes.jar" .)
"$tools/d8" --min-api 28 --release --lib "$android" --output "$tmp/dex" "$tmp/classes.jar"
(cd "$tmp/dex" && zip -q "$tmp/res.apk" classes.dex)
"$tools/zipalign" -f -p 4 "$tmp/res.apk" "$tmp/aligned.apk"
"$tools/apksigner" sign --ks "$ANDROID_SIGNING_KEY" --ks-key-alias sticker4m3-beta --ks-pass "file:$ANDROID_SIGNING_PASSWORD_FILE" --out out/Sticker4M3-0.2.0.apk "$tmp/aligned.apk"
"$tools/apksigner" verify --verbose --print-certs out/Sticker4M3-0.2.0.apk
