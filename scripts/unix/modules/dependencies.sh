initialize_dependencies() {
    echo '[INFO] Copying runtime dependencies...'
    mkdir -p "$PACKAGE_DIR"
    mvn -B -ntp dependency:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=$PACKAGE_DIR"
    [[ -s "$ROOT/target/$JAR_NAME" ]] || { echo 'Main JAR missing or empty' >&2; return 1; }
    cp "$ROOT/target/$JAR_NAME" "$PACKAGE_DIR/"
}
