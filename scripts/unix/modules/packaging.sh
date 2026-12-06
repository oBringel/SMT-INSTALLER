
get_package_version() {
    local package_version="$VERSION"

    if [[ "$PLATFORM" == "macos" ]]; then
        if [[ "$VERSION" == 0.* ]]; then
            package_version="1.${VERSION#0.}"
        fi
    fi

    printf '%s\n' "$package_version"
}

new_app_image() {
    local package_version

    package_version="$(get_package_version)"

    echo '[INFO] Generating application image...'
    echo "[INFO] Platform: $PLATFORM"
    echo "[INFO] Project version: $VERSION"
    echo "[INFO] JPackage version: $package_version"

    mkdir -p "$OUTPUT_DIR"

    if [[ -e "$APP_IMAGE" || -L "$APP_IMAGE" ]]; then
        echo "Existing image: $APP_IMAGE. Close the app and remove or move this image before rebuilding." >&2
        return 1
    fi

    "$JPACKAGE" \
        --type app-image \
        --name "$APP_NAME" \
        --app-version "$package_version" \
        --input "$PACKAGE_DIR" \
        --main-jar "$JAR_NAME" \
        --main-class "$MAIN_CLASS" \
        --dest "$OUTPUT_DIR" \
        --vendor SMT
}
