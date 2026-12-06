#!/usr/bin/env bash

set -euo pipefail

PLATFORM=linux

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

cd "$ROOT"

for module in configuration architecture build dependencies validation packaging distribution integrity; do
    source "$SCRIPT_DIR/modules/$module.sh"
done

configure_project
test_preflight
detect_architecture
invoke_maven_build
initialize_dependencies
new_app_image
assert_app_image
new_distribution_archive
new_checksum
assert_checksum

echo "[SUCCESS] Distribution ready: $ARCHIVE"