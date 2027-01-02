#!/usr/bin/env bash
# The steps of the trial, see README.md. Usage: trial.sh install | runtime | device | app NAME | print
set -uo pipefail
here=$(cd "$(dirname "$0")" && pwd)
VERSION=0.25.0
SHA256=2e7c344c3da4cd364fa86817b38115d1d2eed3a158544199129643d529ef98f3
RUNTIME=24B8117 # iOS 27.2
MODEL="iPhone 17 Pro"
PHONE=skuare
NAME="CASIO GW-B5600#"
BUNDLE=${BUNDLE:-xyz.d1n0.skuare}
OUT=${OUT:-$PWD/out}
mkdir -p "$OUT"

say() { printf '\n=== %s %s\n' "$(date -u +%T)" "$*"; }
phone() { timeout "${T:-120}" x86sim --phone "$PHONE" "$@"; }

# a screenshot and the screen as text, named $1
shot() {
	say "screen: $1"
	phone screenshot "$OUT/$1.png" || echo "screenshot failed"
	phone snapshot 2>&1 | tee "$OUT/$1.txt"
}

cmd_install() {
	df -h / /mnt 2>/dev/null; free -g; nproc; uname -r
	local file=$X86SIM_HOME/x86sim.AppImage
	mkdir -p "$X86SIM_HOME/bin"
	curl -fsSL --retry 3 -o "$file" "https://github.com/x86sim/x86sim/releases/download/v$VERSION/x86sim-$VERSION-x86_64.AppImage" || exit 1
	echo "$SHA256  $file" | sha256sum -c || exit 1
	chmod +x "$file"
	# no FUSE on the runner, so unpack it once
	(cd "$X86SIM_HOME" && ./x86sim.AppImage --appimage-extract >/dev/null) || exit 1
	rm "$file"
	printf '#!/bin/sh\nexec "%s/squashfs-root/AppRun" x86sim "$@"\n' "$X86SIM_HOME" >"$X86SIM_HOME/bin/x86sim"
	chmod +x "$X86SIM_HOME/bin/x86sim"
	# Kable asks for 1804 in its long form. CoreBluetooth treats both forms as one UUID, but x86sim 0.25.0 compares the
	# bytes and always shortens the peripheral's. So keep the long form: break the suffix that it looks for.
	python3 - "$X86SIM_HOME"/squashfs-root/usr/share/x86sim/payload/host/bluetoothsim/arm64/bluetoothsim <<-'EOF' || exit 1
		import sys
		path, suffix = sys.argv[1], b"-0000-1000-8000-00805F9B34FB"
		data = open(path, "rb").read()
		assert data.count(suffix) == 1
		open(path, "wb").write(data.replace(suffix, suffix.lower()))
	EOF
	sudo sysctl -w kernel.apparmor_restrict_unprivileged_userns=0
	sudo sysctl -w fs.inotify.max_user_instances=1024
	x86sim version
	x86sim aot setup check || true
}

cmd_runtime() {
	time timeout 5400 x86sim runtime fetch "$RUNTIME" || exit 1
	df -h / /mnt
	# without it the device still boots, only slower
	time timeout "${AOT_SECS:-4500}" x86sim aot update || echo "pre-translation stopped: $?"
	df -h / /mnt
}

cmd_device() {
	x86sim device create --model "$MODEL" "$PHONE" || exit 1
	x86sim fidelity "$PHONE" fast
	x86sim features --help | head -30
	"$here/pretend_watch.py" describe >"$OUT/watch.json"
	# adding it also turns the device's Bluetooth feature on, from the next start
	phone bluetooth add "$OUT/watch.json"
	time x86sim start "$PHONE" --wait 300
	time T=1000 phone wait home 900 || { x86sim aot sim status; phone capture --out "$OUT" ; exit 1; }
	phone bluetooth list
	shot home
	say "AccessorySetupKit's parts"
	phone ps | grep -iE 'deviceaccess|accessory|bluetooth' || echo "none running"
	find "$X86SIM_DATA"/runtimes/*-"$RUNTIME"-arm64 \( -iname '*deviceaccess*' -o -iname 'AccessorySetup*' \) -not -name '*.strings' 2>/dev/null | head -30
}

cmd_app() {
	local name=$1 app=$2
	say "app $name"
	phone terminate "$BUNDLE" >/dev/null 2>&1
	phone uninstall "$BUNDLE" >/dev/null 2>&1
	T=600 phone install "$app" || return 1
	phone privacy grant bluetooth "$BUNDLE" || echo "no privacy service for Bluetooth"
	: >"$OUT/$name-watch.log"
	PATH=$PATH python3 -u "$here/pretend_watch.py" run "$PHONE" >"$OUT/$name-watch.log" 2>&1 &
	local watch=$!
	# CoreBluetooth has no permission check in a simulator, so the permission reads as not decided for good. The app
	# then shows the pairing button only if nothing makes it read the permission again: start it until the button is there.
	local try ready=
	for try in 1 2 3 4 5 6; do
		say "$name: start $try"
		phone terminate "$BUNDLE" >/dev/null 2>&1
		T=300 phone launch "$BUNDLE"
		for _ in $(seq 12); do
			phone snapshot 2>/dev/null | grep -E '"(Allow|OK|Pair a new watch)"' >"$OUT/found" && cat "$OUT/found"
			# a question from iOS lies over the app and takes the taps
			grep -q '"Allow"' "$OUT/found" && { phone tap "Allow" --after none; sleep 1; continue; }
			grep -q '"OK"' "$OUT/found" && { phone tap "OK" --after none; sleep 1; continue; }
			grep -q 'Pair a new watch' "$OUT/found" && { ready=1; break 2; }
			phone app-state "$BUNDLE" | grep -q 'not running' && break 2
			sleep 2
		done
	done
	say "$name: pair the pretend watch"
	[ -n "$ready" ] && phone tap "Pair a new watch"
	sleep 6
	shot "$name-5-pairing"
	sleep 20
	shot "$name-6-paired"
	phone bluetooth list
	if phone tap "Open"; then
		sleep 10
		shot "$name-7-watch"
		for tab in Alarms Timer Reminders Settings; do
			phone tap "$tab" && { sleep 5; shot "$name-8-$tab"; }
		done
	fi

	# Apple's picker, where the app uses it
	for button in "$NAME" "Set Up" "Allow" "Done"; do
		phone tap "$button" --after none 2>/dev/null && { sleep 5; shot "$name-7-picker-$(tr -dc A-Za-z <<<"$button")"; }
	done
	say "$name: what the watch saw"
	cat "$OUT/$name-watch.log"
	phone bluetooth log | tail -150
	say "$name: the app's log"
	phone app-state "$BUNDLE"
	T=180 phone logs "$BUNDLE" 2>&1 | grep -vE 'EventDispatch|send gesture' | tail -250
	say "$name: the app's own lines"
	T=180 phone log show --last 5m 2>&1 | grep -E ' skuare(\[|:)' | grep -vE 'UIKit|BackBoard|Keyboard|FrontBoard|Metal|network:|CoreAnimation|GenerativeModels|CoreFoundation|xpc:' | cut -c1-400 | tail -120
	for f in $(ls -t "$X86SIM_CACHE/a64prefix-$PHONE"/private/var/tmp/x86sim-a64/skuare.*.log | head -1); do
		echo "-- $f"; head -60 "$f" | cut -c1-400
	done
	say "$name: the system's words on accessories"
	T=180 phone log show --last 5m 2>&1 | grep -iE 'deviceaccess|accessorysetup|ASAccessory|DASession|com.apple.AccessorySetup|PermittedBluetooth' |
		grep -vE 'containermanager|TransactionLog|DeviceAccessClient|SBApplication|launchservices' | cut -c1-500 | tail -150
	phone ps | grep -iE 'deviceaccess|accessory|bluetooth'
	say "$name: the app's own demo watch"
	phone tap "More options"
	phone tap "Connect to a demo watch"
	sleep 8
	shot "$name-3-demo"
	for tab in Alarms Timer Reminders Settings; do
		phone tap "$tab" --after none && { sleep 3; shot "$name-4-$tab"; }
	done

	kill $watch 2>/dev/null
	say "$name: result"
	local ok=0
	for want in "connect " "answer 26EB002D 22" "answer 26EB0024" "answer 26EB002D 1d"; do
		if grep -q "$want" "$OUT/$name-watch.log"; then echo "yes  $want"; else echo "NO   $want"; ok=1; fi
	done
	return $ok
}

# the artifact host is not reachable from everywhere, so the pictures also go in the job log
cmd_print() {
	for f in "$OUT"/*.png; do
		[ -f "$f" ] || continue
		echo "-----BEGIN PICTURE $(basename "$f" .png)"
		convert "$f" -resize 420x -quality 70 jpg:- | base64 -w 3000
		echo "-----END PICTURE"
	done
}

"cmd_$1" "${@:2}"
