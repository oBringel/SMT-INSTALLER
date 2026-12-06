checksum_command() {
    if [[ "$PLATFORM" == linux ]]; then sha256sum "$@"; else shasum -a 256 "$@"; fi
}
new_checksum() {
    (cd "$OUTPUT_DIR"; checksum_command "${ARCHIVE##*/}" > "${ARCHIVE##*/}.sha256")
}
assert_checksum() {
    (cd "$OUTPUT_DIR"; checksum_command -c "${ARCHIVE##*/}.sha256")
}
