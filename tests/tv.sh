#!/bin/bash
# Exercise device selection without contacting a real TV.
set -euo pipefail
cd "$(dirname "$0")/.."

adb() {
  if [ "$1" = devices ]; then
    echo "other device model:Other transport_id:1"
    echo "offline offline model:$TV_MODEL transport_id:2"
    [ "$scenario" != none ] || return 0
    if [ "$scenario" = spaced ]; then
      echo "adb-tv (2)._adb-tls-connect._tcp device model:$TV_MODEL transport_id:13"
      return 0
    fi
    echo "usb device model:$TV_MODEL transport_id:13"
    [ "$scenario" != single ] || return 0
    echo "wifi device model:$TV_MODEL transport_id:14"
    return 0
  fi
  case "$scenario:$2" in
    failed:13|failed_last:14) return 1 ;;
    blank:14) echo "" ;;
    unknown:14) echo unknown ;;
    different:14) echo second ;;
    *) echo first ;;
  esac
}

for scenario in single duplicate spaced; do
  ( . ./scripts/tv.sh; [[ "$TV" == 13 ]] )
done
for scenario in none failed failed_last blank unknown different; do
  if ( . ./scripts/tv.sh ) 2>/dev/null; then
    echo "Unexpected selection for $scenario" >&2
    exit 1
  fi
done
echo "Device selection tests passed"
