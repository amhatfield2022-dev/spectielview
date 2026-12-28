#!/usr/bin/env bash
# SpectielView manual APK build pipeline (aapt2 + kotlinc + d8 + zipalign + apksigner).
# Same reason as Jarvis's pipeline: this sandbox blocks Gradle's client<->daemon
# localhost socket, so Gradle cannot run here. On a normal machine,
# `gradle assembleDebug` in this directory does the same job.
# Dependencies are fetched by build-manual/resolve.py (curl-based) into build-manual/deps/.
set -euo pipefail
cd "$(dirname "$0")"
source "$HOME/workspace/android-toolchain/env.sh"
SDK="$ANDROID_HOME"
BT="$SDK/build-tools/35.0.0"
AJAR="$SDK/platforms/android-35/android.jar"
KOTLINC="$HOME/workspace/android-toolchain/kotlinc/bin/kotlinc"
BM="build-manual"
WORK="$BM/work"
OUT="app/build/outputs/apk/debug"
PKG="com.spectrix.spectielview"
VCODE=3
VNAME="0.2.0-m1live"

rm -rf "$WORK"; mkdir -p "$WORK/res" "$WORK/gen" "$WORK/libgen" "$WORK/dex" "$OUT"

# --- Extract AARs -----------------------------------------------------------
rm -rf "$BM/aarx"; mkdir -p "$BM/aarx"
while read -r fname; do
  case "$fname" in
    *.aar) n="${fname%.aar}"; mkdir -p "$BM/aarx/$n"; unzip -qo "$BM/deps/$fname" -d "$BM/aarx/$n" ;;
  esac
done < "$BM/deps-list.txt"

# --- Manifest: inject package + merge library permissions -------------------
python3 - <<'PY'
import glob, re
man = open("app/src/main/AndroidManifest.xml").read()
perms = set(re.findall(r'android\.permission\.[A-Z_]+', man))
for f in glob.glob("build-manual/aarx/*/AndroidManifest.xml"):
    txt = open(f, encoding="utf-8", errors="ignore").read()
    for p in re.findall(r'uses-permission[^>]*android:name="(android\.permission\.[A-Z_]+)"', txt):
        perms.add(p)
add = "".join(f'    <uses-permission android:name="{p}" />\n' for p in sorted(perms)
              if f'android:name="{p}"' not in man)
man = man.replace("<application", add + "    <application")
man = man.replace("<manifest ", '<manifest package="com.spectrix.spectielview" ', 1)
open("build-manual/work/AndroidManifest.xml", "w").write(man)
print("merged permissions:", len(perms))
PY

# --- Resources: compile app + every library res, then link ------------------
"$BT/aapt2" compile --dir app/src/main/res -o "$WORK/res/app.zip"
RESZIPS=("$WORK/res/app.zip")
for d in "$BM"/aarx/*/; do
  n=$(basename "$d")
  if [ -d "$d/res" ] && [ -n "$(ls -A "$d/res" 2>/dev/null)" ]; then
    "$BT/aapt2" compile --dir "$d/res" -o "$WORK/res/$n.zip" 2>/dev/null || true
    [ -f "$WORK/res/$n.zip" ] && RESZIPS+=("$WORK/res/$n.zip")
  fi
done
ASSETS=()
[ -d app/src/main/assets ] && ASSETS+=(-A app/src/main/assets)
for d in "$BM"/aarx/*/; do [ -d "$d/assets" ] && ASSETS+=(-A "$d/assets"); done
"$BT/aapt2" link -o "$WORK/base.apk" -I "$AJAR" \
  --manifest "$WORK/AndroidManifest.xml" \
  --java "$WORK/gen" --auto-add-overlay \
  --output-text-symbols "$WORK/symbols.txt" \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code $VCODE --version-name "$VNAME" \
  "${ASSETS[@]}" "${RESZIPS[@]}"

# --- Library R classes with final ids ---------------------------------------
python3 "$BM/gen_lib_r.py" "$WORK/symbols.txt" "$BM/aarx" "$WORK/libgen"

# --- Classpath: library classes.jars + plain jars (skip non-jvm redirects) --
CP="$AJAR"
for j in "$BM"/aarx/*/classes.jar; do [ -f "$j" ] && CP="$CP:$j"; done
while read -r fname; do
  case "$fname" in *.jar) CP="$CP:$BM/deps/$fname" ;; esac
done < "$BM/deps-list.txt"

# --- Kotlin + R sources ------------------------------------------------------
# NOTE: the standalone kotlinc's plugin API mismatches the Compose compiler
# plugin in this toolchain, so compilation runs on the embeddable compiler
# (org.jetbrains.kotlin:kotlin-compiler-embeddable:2.0.20, fetched into deps/)
# with the embeddable Compose plugin — the same pairing Gradle itself uses.
find app/src/main/java "$WORK/gen" "$WORK/libgen" -name '*.kt' -o -name '*.java' > "$WORK/sources.txt"
ANNOT_JAR=$(ls "$BM"/deps/annotations-*.jar | head -1)
LAUNCH_CP="$BM/deps/kotlin-compiler-embeddable-2.0.20.jar:$BM/deps/kotlin-stdlib-2.0.20.jar:$BM/deps/kotlinx-coroutines-core-jvm-1.7.3.jar:$ANNOT_JAR:$BM/deps/trove4j-1.0.20200330.jar"
mapfile -t SRCS < "$WORK/sources.txt"
"$JAVA_HOME/bin/java" -cp "$LAUNCH_CP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -no-stdlib -no-reflect \
  -classpath "$CP" -jvm-target 17 \
  -Xplugin="$BM/deps/kotlin-compose-compiler-plugin-embeddable-2.0.20.jar" \
  -d "$WORK/classes.jar" "${SRCS[@]}"

# --- R classes: compile the generated .java for real -------------------------
# K2JVMCompiler READS .java sources for symbols but emits NO bytecode for
# them (Gradle pairs it with javac; this pipeline originally did not). In the
# M1 build every R class — the app's own com.spectrix.spectielview.R and all
# library R classes from gen_lib_r.py — was therefore missing from the dex,
# and the first composition (ContactsScreen: painterResource(R.drawable
# .eye_mark)) died with NoClassDefFoundError before the first frame. Compile
# the R sources with javac and put them FIRST in the dex inputs.
mkdir -p "$WORK/javaclasses"
find "$WORK/gen" "$WORK/libgen" -name '*.java' > "$WORK/jsources.txt"
"$JAVA_HOME/bin/javac" --release 17 -cp "$AJAR" -d "$WORK/javaclasses" @"$WORK/jsources.txt"
"$JAVA_HOME/bin/jar" cf "$WORK/r-classes.jar" -C "$WORK/javaclasses" .

# --- Dex ---------------------------------------------------------------------
DEX_INPUTS=("$WORK/r-classes.jar" "$WORK/classes.jar")
for j in "$BM"/aarx/*/classes.jar; do [ -f "$j" ] && DEX_INPUTS+=("$j"); done
while read -r fname; do
  case "$fname" in
    *.jar)
      case "$fname" in kotlin-compose-compiler-plugin-embeddable*) continue;; esac
      DEX_INPUTS+=("$BM/deps/$fname") ;;
  esac
done < "$BM/deps-list.txt"
mapfile -t DEX_FINAL < <(python3 "$BM/dedupe_jars.py" "$WORK/dexjars" "${DEX_INPUTS[@]}")
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$WORK/dex" "${DEX_FINAL[@]}"

# --- Guard: the app R class MUST be in the dex output (M1 regression) --------
if ! grep -aq 'Lcom/spectrix/spectielview/R\$drawable;' "$WORK"/dex/classes*.dex; then
  echo "FATAL: com.spectrix.spectielview.R missing from dex output" >&2
  exit 1
fi
echo "guard ok: app R class present in dex"

# --- Assemble ----------------------------------------------------------------
cp "$WORK/base.apk" "$WORK/unsigned.apk"
(cd "$WORK/dex" && zip -q "../unsigned.apk" classes*.dex)
# Native libraries from AARs, stored uncompressed
mkdir -p "$WORK/nativelib"
found_native=0
for d in "$BM"/aarx/*/; do
  if [ -d "$d/jni" ]; then
    for abi in "$d/jni"/*/; do
      a=$(basename "$abi"); mkdir -p "$WORK/nativelib/lib/$a"
      cp "$abi"/*.so "$WORK/nativelib/lib/$a/" 2>/dev/null && found_native=1
    done
  fi
done
if [ "$found_native" = 1 ]; then (cd "$WORK/nativelib" && zip -q -0 "../unsigned.apk" -r lib); fi

# --- Sign (debug key, generated once; never the Jarvis keystore) -------------
mkdir -p signing
if [ ! -f signing/debug.keystore ]; then
  keytool -genkeypair -keystore signing/debug.keystore -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass android -keypass android \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
"$BT/zipalign" -f -p 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
"$BT/apksigner" sign --ks signing/debug.keystore --ks-key-alias androiddebugkey \
  --ks-pass pass:android --key-pass pass:android \
  --out "$OUT/app-debug.apk" "$WORK/aligned.apk"
"$BT/apksigner" verify "$OUT/app-debug.apk"
ls -lh "$OUT/app-debug.apk"
"$BT/aapt2" dump badging "$OUT/app-debug.apk" | sed -n "1,4p"

# --- Deliverable: bare filename at the repo root ------------------------------
cp "$OUT/app-debug.apk" ../SpectielView3.apk
sha256sum ../SpectielView3.apk
