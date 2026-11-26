#!/bin/bash
# Builds build/sirena-tapo.apk with the bare Android SDK tools (no Gradle, no Android Studio).
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/37.0.0"
JAR="$SDK/platforms/android-36/android.jar"
KS="$HOME/.android/debug.keystore"

rm -rf build/app && mkdir -p build/app/classes

if [ ! -f "$KS" ]; then
  mkdir -p "$(dirname "$KS")"
  # Standard Android debug key (public, well-known password): fine for a sideloaded personal app.
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey \
    -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000 >/dev/null
fi

"$BT/aapt2" compile --dir res -o build/app/res.zip
"$BT/aapt2" link -o build/app/base.apk -I "$JAR" --manifest AndroidManifest.xml build/app/res.zip \
  --min-sdk-version 34 --target-sdk-version 36 --version-code 1 --version-name 1.0.0
javac --release 17 -Xlint:-options -classpath "$JAR" -d build/app/classes $(find src -name '*.java')
"$BT/d8" --release --min-api 34 --lib "$JAR" --output build/app $(find build/app/classes -name '*.class')
(cd build/app && cp base.apk unsigned.apk && zip -q unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/app/unsigned.apk build/app/aligned.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --out build/sirena-tapo.apk build/app/aligned.apk
echo "Built build/sirena-tapo.apk"
