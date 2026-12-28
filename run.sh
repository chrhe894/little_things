#!/usr/bin/env bash
# Starts the Minecraft dev client with one mod loaded.
#
# Usage: ./run.sh [mod] [--dev]
#   mod     which mod to run (default: nordicberries)
#   --dev   open the survival test world "surv_test_world" instead of the default "test_world"
#
# If the world exists for that mod, it is opened directly. Otherwise the game starts at the title screen.
# The worlds are created by hand once: "test_world" in creative mode, "surv_test_world" in survival mode.
set -euo pipefail
cd "$(dirname "$0")"

MOD="nordicberries"
WORLD="test_world"
MOD_GIVEN=false

for arg in "$@"; do
	case "$arg" in
		--dev)
			WORLD="surv_test_world"
			;;
		-*)
			echo "Unknown option '$arg'. Usage: ./run.sh [mod] [--dev]"
			exit 1
			;;
		*)
			if $MOD_GIVEN; then
				echo "Only one mod can be run at a time. Usage: ./run.sh [mod] [--dev]"
				exit 1
			fi
			MOD="$arg"
			MOD_GIVEN=true
			;;
	esac
done

if [ ! -f "$MOD/build.gradle" ]; then
	echo "Unknown mod '$MOD'. Available:"
	ls -d */ | while read -r d; do [ -f "${d}build.gradle" ] && echo "  ${d%/}"; done
	exit 1
fi

ARGS=()
if [ -d "$MOD/run/saves/$WORLD" ]; then
	echo "Opening world '$WORLD' for $MOD."
	ARGS+=("-PquickPlayWorld=$WORLD")
else
	echo "No world '$WORLD' yet for $MOD. Create it once in the game and it will open automatically next time."
fi

./gradlew ":$MOD:runClient" "${ARGS[@]}" --console=plain
