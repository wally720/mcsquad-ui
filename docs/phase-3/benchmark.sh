#!/usr/bin/env bash
# Run with a fresh 1920x1080 Minecraft QA client, GUI 3, in a local survival world.
set -euo pipefail
: "${DISPLAY:?Requires X11}"
: "${STUDIO_CSV:?Set STUDIO_CSV to the absolute path of studio.csv in the client working directory}"
duration=${SECONDS_PER_SCENE:-20}
window=$(xdotool search --onlyvisible --class com.mojang.minecraft | tail -1)
eval "$(xdotool getwindowgeometry --shell "$window")"
[[ $WIDTH == 1920 && $HEIGHT == 1080 ]] || { echo 'Expected 1920x1080'; exit 1; }
xdotool windowfocus "$window"
key(){ xdotool key --delay 150 "$1"; sleep 1; }
page(){
    xdotool mousemove --window "$window" 160 "$1"
    sleep .4
    xdotool click 1
    sleep .4
    xdotool mousemove --window "$window" 40 40
    sleep "$duration"
}
key F8
sleep "$duration"
key Escape
key F9
sleep "$duration"
key F9
key F7
page 315
page 510
page 805
page 1006
key F10
key Escape
python3 "$(dirname "$0")/summarize.py" "$STUDIO_CSV"
