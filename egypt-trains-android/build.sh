#!/bin/bash
# Egypt Trains - native Android build. No Gradle, no AndroidX, no dependencies.
# Package com.instinct.trains, versionCode 89, versionName 11.8, minSdk 21, targetSdk 34.
#
# Needs: JDK 17, Android build-tools 34 (aapt2, d8, zipalign, apksigner) and platform android-34
# (android.jar). Point the script at them with ANDROID_BT / ANDROID_JAR, or edit the defaults.
#
# Signing is read from the environment so that no key material lives in this repository:
#   KEYSTORE=/path/to/release.jks KS_ALIAS=egypttrains KS_PASS=... KEY_PASS=... ./build.sh
# The app must be signed with the same key as the published one or Android refuses it as an update.
#
# Steps: aapt2 compile -> aapt2 link (with assets) -> javac (source/target 8) -> d8 -> zip
# classes.dex into the apk -> zipalign -> apksigner.
set -e
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="${ANDROID_BT:-/opt/android/build-tools/34.0.0}"
AJ="${ANDROID_JAR:-/opt/android/platforms/android-34/android.jar}"
P="$(cd "$(dirname "$0")" && pwd)"
B="${OUT:-/tmp/egypt-trains-build}"
VER_CODE=89
VER_NAME=11.8
OUTAPK="${OUTAPK:-$P/EgyptTrains-$VER_NAME.apk}"

rm -rf "$B"; mkdir -p "$B/gen" "$B/classes" "$B/dex"
echo "== aapt2 compile"
"$BT/aapt2" compile --dir "$P/res" -o "$B/res.zip"
echo "== aapt2 link"
"$BT/aapt2" link -o "$B/base.apk" -I "$AJ" --manifest "$P/AndroidManifest.xml" -R "$B/res.zip" \
  --java "$B/gen" --min-sdk-version 21 --target-sdk-version 34 \
  --version-code "$VER_CODE" --version-name "$VER_NAME" -A "$P/assets" --auto-add-overlay
echo "== javac"
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$AJ" -d "$B/classes" \
  $(find "$P/src" "$B/gen" -name '*.java')
echo "== d8"
"$BT/d8" --min-api 21 --lib "$AJ" --output "$B/dex" $(find "$B/classes" -name '*.class')
echo "== package"
cd "$B/dex" && zip -q "$B/base.apk" classes.dex
"$BT/zipalign" -p -f 4 "$B/base.apk" "$B/aligned.apk"
if [ -z "${KEYSTORE:-}" ]; then
  echo "KEYSTORE is not set - the aligned apk is at $B/aligned.apk but it is not signed" >&2
  exit 1
fi
echo "== sign"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "${KS_ALIAS:-egypttrains}" \
  --ks-pass env:KS_PASS --key-pass env:KEY_PASS \
  --min-sdk-version 21 --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out "$OUTAPK" "$B/aligned.apk"
echo "== done"
ls -la "$OUTAPK"
sha256sum "$OUTAPK"
