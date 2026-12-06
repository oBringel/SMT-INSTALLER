new_distribution_archive() {
    ARCHIVE="$OUTPUT_DIR/smt-installer-$VERSION-$PLATFORM-$ARCHITECTURE.tar.gz"
    tar -czf "$ARCHIVE" -C "$OUTPUT_DIR" "$IMAGE_NAME"
    [[ -s "$ARCHIVE" ]] || { echo 'Archive missing or empty' >&2; return 1; }
}
