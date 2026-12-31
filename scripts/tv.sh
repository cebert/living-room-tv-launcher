# The other scripts load this file to find your TV. Don't run it directly.
#
# Set TV_MODEL to the value after "model:" in "adb devices -l".
#
# $TV holds the ADB connection number for "adb -t".
# Use on_tv to run a command on the TV.
#   on_tv pm list packages
TV_MODEL="SmartTV_4K_FFM_SE"

devices=$(adb devices -l) || exit 1
ids=$(printf '%s\n' "$devices" | awk -v model="$TV_MODEL" '
  {
    # The name can contain spaces, so look for the state instead of counting fields.
    ready = matched = 0
    id = ""
    for (i = 2; i <= NF; i++) {
      if ($i == "device") ready = 1
      if ($i == "model:" model) matched = 1
      if ($i ~ /^transport_id:[0-9]+$/) id = substr($i, 14)
    }
    if (ready && matched && id != "") print id
  }')
[ -n "$ids" ] || { echo "TV not connected over adb" >&2; exit 1; }

# USB and Wi-Fi connections may point to the same TV.
TV=""
for id in $ids; do
  if ! serial=$(adb -t "$id" shell getprop ro.serialno </dev/null) ||
     [[ ! "$serial" =~ ^[[:alnum:]_.-]+$ || "$serial" == unknown ]]; then
    echo "Cannot verify TV serial number for transport $id" >&2
    exit 1
  fi
  if [ -z "$TV" ]; then
    TV=$id
    first_serial=$serial
  elif [ "$serial" != "$first_serial" ]; then
    echo "More than one $TV_MODEL is connected. Disconnect the others first." >&2
    exit 1
  fi
done
on_tv() { adb -t "$TV" shell "$@" </dev/null; }
