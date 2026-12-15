#!/bin/bash
set -e
export JAVA_HOME=/tmp/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
BT=/tmp/bt34/android-14
AJ=/tmp/sdk/platforms/android-34/android.jar
P=/tmp/native
B=/tmp/build
rm -rf $B; mkdir -p $B/gen $B/classes $B/dex
echo "== aapt2 compile"
$BT/aapt2 compile --dir $P/res -o $B/res.zip
echo "== aapt2 link"
$BT/aapt2 link -o $B/base.apk -I $AJ --manifest $P/AndroidManifest.xml -R $B/res.zip \
  --java $B/gen --min-sdk-version 21 --target-sdk-version 34 \
  --version-code 101 --version-name 13.0 -A $P/assets --auto-add-overlay
echo "== javac"
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath $AJ -d $B/classes \
  $(find $P/src $B/gen -name '*.java')
echo "== d8"
$BT/d8 --min-api 21 --lib $AJ --output $B/dex $(find $B/classes -name '*.class')
echo "== package"
cd $B/dex && zip -q $B/base.apk classes.dex
$BT/zipalign -p -f 4 $B/base.apk $B/aligned.apk
$BT/apksigner sign --ks "${KEYSTORE:?}" --ks-key-alias "${KS_ALIAS:-egypttrains}" \
  --ks-pass env:KS_PASS --key-pass env:KEY_PASS \
  --min-sdk-version 21 --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out /tmp/EgyptTrains-13.0-native.apk $B/aligned.apk
echo "== done"
ls -la /tmp/EgyptTrains-13.0-native.apk
sha256sum /tmp/EgyptTrains-13.0-native.apk
