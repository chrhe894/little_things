#!/usr/bin/env bash
# Starts the Minecraft dev client with one mod loaded.
# Usage: ./run.sh [mod]    (default: nordicberries)
# If a world named "test_world" exists for that mod, it is opened directly.
set -euo pipefail
cd "$(dirname "$0")"

MOD="${1:-nordicberries}"
if [ ! -f "$MOD/build.gradle" ]; then
	echo "Unknown mod '$MOD'. Available:"
	ls -d */ | while read -r d; do [ -f "${d}build.gradle" ] && echo "  ${d%/}"; done
	exit 1
fi

WORLD="test_world"
ARGS=()
if [ -d "$MOD/run/saves/$WORLD" ]; then
	ARGS+=("-PquickPlayWorld=$WORLD")
else
	echo "No '$WORLD' yet for $MOD. Create it once in the game and it will open automatically next time."
fi

./gradlew ":$MOD:runClient" "${ARGS[@]}" --console=plain
