#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out_dir="$(mktemp -d)"
trap 'rm -rf "$out_dir"' EXIT
javac -d "$out_dir" app/src/main/java/dev/atif/greeremote/GreeProtocol.java app/src/test/java/dev/atif/greeremote/GreeProtocolTest.java
java -cp "$out_dir" dev.atif.greeremote.GreeProtocolTest
