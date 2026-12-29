#!/usr/bin/env bash
# Starts the Minecraft dev client with one mod loaded.
#
# Usage: ./run.sh [mod] [--dev] [--with other-mod ...]
#   mod     which mod to run (default: nordicberries)
#   --dev   open the survival test world "surv_test_world" instead of the default "test_world"
#   --with  also load these mods (their jars are built and copied into the run folder of the main mod)
#
# If the world exists for that mod, it is opened directly. Otherwise the game starts at the title screen.
# The worlds are created by hand once: "test_world" in creative mode, "surv_test_world" in survival mode.
set -euo pipefail
MOD="nordicberries"
WORLD="test_world"
MOD_GIVEN=false
WITH=false
EXTRAS=()
USAGE="Usage: ./run.sh [mod] [--dev] [--with other-mod ...]"
for arg in "$@"; do
	case "$arg" in
		--dev)
			WORLD="surv_test_world"
			;;
		--with)
			WITH=true
			;;
		-*)
			echo "Unknown option '$arg'. $USAGE"
			exit 1
			;;
		*)
			if $WITH; then
				EXTRAS+=("$arg")
			elif $MOD_GIVEN; then
				echo "Only one main mod can be run. Use --with to load more. $USAGE"
				exit 1
			else
				MOD="$arg"
				MOD_GIVEN=true
			fi
			;;
	esac
done
if [ ${#EXTRAS[@]} -gt 0 ] && ! $MOD_GIVEN; then
	echo "Name the main mod before --with, for example: ./run.sh dangerindicator --dev --with potionbag"
	echo "(Everything after --with is an extra mod, so without a main mod it would start $MOD.)"
	exit 1
fi
echo "Main mod: $MOD. Extra mods: ${EXTRAS[*]:-none}."
is_mod() {
	[ -f "$1/build.gradle" ]
}
if ! is_mod "$MOD"; then
	echo "Unknown mod '$MOD'. Available:"
	ls -d */ | while read -r d; do [ -f "${d}build.gradle" ] && echo "  ${d%/}"; done
	exit 1
fi
for extra in "${EXTRAS[@]}"; do
	if ! is_mod "$extra"; then
		echo "Unknown mod '$extra' after --with."
		exit 1
	fi
	if [ "$extra" = "$MOD" ]; then
		echo "'$extra' is the main mod already."
		exit 1
	fi
done

# Jars copied by an earlier run are removed first, so a plain run loads only the main mod.
mkdir -p "$MOD/run/mods"
rm -f "$MOD/run/mods"/extra-*.jar
for extra in "${EXTRAS[@]}"; do
	echo "Building $extra and adding it to $MOD."
	./gradlew ":$extra:jar" --console=plain -q
	JAR=$(ls "$extra/build/libs/$extra"-*.jar | grep -v -- "-sources.jar" | head -n 1)
	cp "$JAR" "$MOD/run/mods/extra-$extra.jar"
done

ARGS=()
if [ -d "$MOD/run/saves/$WORLD" ]; then
	echo "Opening world '$WORLD' for $MOD."
	ARGS+=("-PquickPlayWorld=$WORLD")
else
	echo "No world '$WORLD' yet for $MOD. Create it once in the game and it will open automatically next time."
fi
./gradlew ":$MOD:runClient" "${ARGS[@]}" --console=plain
