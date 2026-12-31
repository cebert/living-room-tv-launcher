#!/bin/bash
# From the launcher folder, copy config.example.sh to config.sh and edit it.
#
#   ./build.sh            builds and signs build/eberts.apk
#   ./build.sh install    also installs or updates the app on the TV
#
# Use JDK 17, zip and the Android SDK's platforms/android-34 and
# build-tools/34.0.0. Set JAVA_HOME and ANDROID_HOME as needed. Only the install
# option needs a TV connected with ADB. It leaves the default home screen alone.
#
# Back up signing.keystore so you can sign updates with the same key.
# The password is in this script. Use the key only for this app.
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/34.0.0"
JAR="$SDK/platforms/android-34/android.jar"

# Load both settings and check the format of NWS_GRID.
[ -f config.sh ] || { echo "Copy config.example.sh to config.sh and fill it in first"; exit 1; }
. ./config.sh
[[ "$NWS_GRID" =~ ^[A-Z]{3}/[0-9]+,[0-9]+$ ]] || { echo "NWS_GRID should look like TOP/32,81"; exit 1; }

# Save TITLE as the app label and NWS_GRID as a Java constant.
# Deleted or renamed classes must not be packaged on the next build.
rm -rf build/classes build/dex
mkdir -p build/classes build/dex build/gen/res/values build/gen/java/tv/eberts/home
T=$(printf %s "$TITLE" | sed -e 's/&/\&amp;/g' -e 's/</\&lt;/g' -e "s/'/\\\\'/g")
printf '<resources><string name="title">%s</string></resources>\n' "$T" > build/gen/res/values/strings.xml
printf 'package tv.eberts.home;\nfinal class Config { static final String NWS_GRID = "%s"; }\n' "$NWS_GRID" > build/gen/java/tv/eberts/home/Config.java

# Package the resources, compile the Java code and add it to the APK.
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" compile --dir build/gen/res -o build/gen.zip
"$BT/aapt2" link -o build/raw.apk -I "$JAR" --manifest AndroidManifest.xml --min-sdk-version 30 --target-sdk-version 34 --version-code 1 --version-name 1.0 build/res.zip build/gen.zip
javac -nowarn -Xlint:-options -source 11 -target 11 -classpath "$JAR" -d build/classes src/tv/eberts/home/*.java build/gen/java/tv/eberts/home/Config.java
"$BT/d8" --release --min-api 30 --lib "$JAR" --output build/dex build/classes/tv/eberts/home/*.class
(cd build/dex && zip -q -j ../raw.apk classes.dex)

# Align the APK and sign it. Create a key if signing.keystore is missing.
"$BT/zipalign" -f 4 build/raw.apk build/eberts.apk
[ -f signing.keystore ] || keytool -genkeypair -keystore signing.keystore -storepass android -keypass android -alias tv -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TV launcher" 2>/dev/null
"$BT/apksigner" sign --ks signing.keystore --ks-pass pass:android build/eberts.apk
ls -la build/eberts.apk

if [ "${1:-}" = install ]; then
  . ../scripts/tv.sh
  adb -t "$TV" install -r build/eberts.apk
fi
