#!/bin/bash
# Connect the TV with ADB first. This enables packages for Android user 0.
#
#   scripts/restore.sh                      everything in disabled-packages.txt
#   scripts/restore.sh PACKAGE [PACKAGE...] only the ones you name
#
# If a command fails, the script names the package and tries the rest.
# It reports the number of failures and exits with status 1 if any failed.
# Use google-home.sh to make Google's home screen the default again.
cd "$(dirname "$0")" && . ./tv.sh || exit 1
[ $# -gt 0 ] || set -- $(cat disabled-packages.txt)
failed=0
for p in "$@"; do on_tv pm enable --user 0 "$p" || { echo "Not restored: $p" >&2; failed=$((failed + 1)); }; done
[ $failed = 0 ] || { echo "$failed not restored" >&2; exit 1; }
