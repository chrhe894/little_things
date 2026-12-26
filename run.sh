#!/usr/bin/env bash
# Starts the Minecraft dev client with the Nordic Berries mod loaded.
# If a world named "test_world" exists, it is opened directly.
set -euo pipefail
cd "$(dirname "$0")"

WORLD="test_world"
ARGS=()
if [ -d "nordicberries/run/saves/$WORLD" ]; then
	ARGS+=("-PquickPlayWorld=$WORLD")
else
	echo "No '$WORLD' yet. Create it once in the game (see README) and it will open automatically next time."
fi

./gradlew :nordicberries:runClient "${ARGS[@]}" --console=plain
