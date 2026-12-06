new_app_image() {
    echo '[INFO] Generating application image...'
    mkdir -p "$OUTPUT_DIR"
    if [[ -e "$APP_IMAGE" || -L "$APP_IMAGE" ]]; then
        echo "Existing image: $APP_IMAGE. Close the app and remove or move this image before rebuilding." >&2
        return 1
    fi
    "$JPACKAGE" --type app-image --name "$APP_NAME" --app-version "$VERSION" --input "$PACKAGE_DIR" --main-jar "$JAR_NAME" --main-class "$MAIN_CLASS" --dest "$OUTPUT_DIR" --vendor SMT
}
