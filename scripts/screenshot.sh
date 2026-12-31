#!/bin/bash
# Saves a screenshot of whatever is on the TV. It doesn't interrupt the TV.
#
#   scripts/screenshot.sh             saves to your Desktop with the date and time
#   scripts/screenshot.sh FILE.png    saves to FILE.png, replacing it if it exists
#
# Connect the TV with ADB first. Home screen shots show your real calendar.
out=${1:-$HOME/Desktop/tv-$(date +%Y%m%d-%H%M%S).png}
[[ "$out" = /* ]] || out="$PWD/$out"
cd "$(dirname "$0")" && . ./tv.sh || exit 1

# Check for a complete PNG before saving, so a failure leaves no broken file.
tmp=$(mktemp) || exit 1
trap 'rm -f "$tmp"' EXIT
adb -t "$TV" exec-out screencap -p > "$tmp" </dev/null
[ "$(head -c 4 "$tmp" | tail -c 3)" = PNG ] && tail -c 12 "$tmp" | grep -aq IEND ||
  { echo "Couldn't take a screenshot. Is the TV on?" >&2; exit 1; }
cp "$tmp" "$out" && echo "Saved $out"
