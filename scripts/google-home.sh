#!/bin/bash
# Connect the TV with ADB, then run scripts/google-home.sh.
#
# This enables Google's setup helper and launcher for Android user 0, then
# sets Google's launcher as the default. The custom launcher stays installed.
#
# It tries all three commands. If any fail, it exits with status 1 and
# keeps any successful changes. Otherwise, it presses Home.
cd "$(dirname "$0")" && . ./tv.sh || exit 1
failed=0
for p in com.google.android.tungsten.setupwraith com.google.android.apps.tv.launcherx; do
  on_tv pm enable --user 0 "$p" || failed=1
done
on_tv cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.HomeActivity || failed=1
[ $failed = 0 ] || { echo "Something didn't work. See the messages above." >&2; exit 1; }
on_tv input keyevent HOME
