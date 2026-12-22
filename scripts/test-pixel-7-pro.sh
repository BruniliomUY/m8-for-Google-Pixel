#!/usr/bin/env bash
# Runs the on-device layout tests on a booted Pixel 7 Pro emulator, once per
# display configuration a real phone can be in. Screenshots go to $OUT_DIR.
set -euo pipefail

OUT_DIR="${OUT_DIR:-build/pixel-7-pro}"
PACKAGE=com.m8droid
RUNNER="$PACKAGE.test/androidx.test.runner.AndroidJUnitRunner"
CUTOUT=com.android.internal.emulation.pixel_7_pro
GESTURES=com.android.internal.systemui.navbar.gestural
BUTTONS=com.android.internal.systemui.navbar.threebutton

./gradlew installDebug installDebugAndroidTest --no-daemon

mkdir -p "$OUT_DIR"
adb shell cmd overlay enable --user 0 "$CUTOUT" || {
  echo "Pixel 7 Pro cutout overlay not found; using the generic punch hole" >&2
  adb shell cmd overlay enable --user 0 com.android.internal.display.cutout.emulation.hole
}

failed=0
run_config() {
  local name="$1" size="$2" density="$3" navigation="$4"
  echo "== $name: $size @ $density dpi, $navigation"
  adb shell wm size "$size"
  adb shell wm density "$density"
  adb shell cmd overlay enable-exclusive --category --user 0 "$navigation"
  sleep 8
  adb shell rm -rf "/sdcard/Android/data/$PACKAGE/files/screenshots"
  # `am instrument` exits 0 even when tests fail, so read its report.
  adb shell am instrument -w "$RUNNER" | tee "$OUT_DIR/$name.txt"
  grep -q '^OK (' "$OUT_DIR/$name.txt" || failed=1
  adb pull "/sdcard/Android/data/$PACKAGE/files/screenshots" "$OUT_DIR/$name" || failed=1
}

run_config qhd-gestures 1440x3120 560 "$GESTURES"
run_config qhd-buttons  1440x3120 560 "$BUTTONS"
run_config fhd-gestures 1080x2340 420 "$GESTURES"

exit "$failed"
