#!/usr/bin/env bash
# Builds the Hexa bench kit: the load-test plugins, the bot client and the protocol files they need, in one zip.
# Usage: bench/make-kit.sh <hexa-bundler-*-mojmap.jar> <output.zip>
# Needs a JDK (javac and jar). CI runs this for every release; you can run it yourself after a build.
set -euo pipefail
BUNDLER=$(realpath "$1"); OUT=$(realpath -m "$2")
REPO=$(cd "$(dirname "$0")/.." && pwd)
WORK=$(mktemp -d); trap 'rm -rf "$WORK"' EXIT
KIT="$WORK/kit"; mkdir -p "$KIT/plugins" "$KIT/bench" "$WORK/gen"

# Minecraft's data generator writes packets.json and registries.json, and the bundler unpacks every library,
# including the Hexa API, which the plugins compile against.
(cd "$WORK/gen" && java -DbundlerMainClass=net.minecraft.data.Main -jar "$BUNDLER" --reports > gen.log 2>&1)
cp "$WORK/gen/generated/reports/packets.json" "$WORK/gen/generated/reports/registries.json" "$KIT/bench/"
CP=$(find "$WORK/gen/libraries" "$WORK/gen/versions" -name '*.jar' | tr '\n' ':')
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) CP=$(cygpath -wp "$CP") ;; esac # Git Bash on Windows

plugin() { # name source plugin.yml
  mkdir -p "$WORK/$1"
  javac -nowarn -d "$WORK/$1" -cp "$CP" "$REPO/bench/$2"
  cp "$REPO/bench/$3" "$WORK/$1/plugin.yml"
  jar cf "$KIT/plugins/$1.jar" -C "$WORK/$1" .
}
plugin HexaBench          plugin/src/main/java/com/minehx/bench/HexaBench.java plugin/src/main/resources/plugin.yml
plugin MoveListenerSample host/movelistener/MoveListenerSample.java           host/movelistener/plugin.yml
plugin HostBench          host/hostbench/HostBench.java                       host/hostbench/plugin.yml

mkdir -p "$WORK/bots"
javac -nowarn -d "$WORK/bots" "$REPO/bench/HexaBots.java"
jar cf "$KIT/bench/bots.jar" -C "$WORK/bots" .
echo 500 > "$KIT/bench/spread.txt" # 1,000x1,000 blocks, like our published tests
cp "$REPO/bench/kit/README.md" "$KIT/README.md"
cp "$REPO/bench/kit/server.properties" "$KIT/server.properties"
cp "$REPO/bench/kit/hexa.yml" "$KIT/hexa.yml"

rm -f "$OUT"; jar cfM "$OUT" -C "$KIT" .
echo "bench kit: $OUT"
