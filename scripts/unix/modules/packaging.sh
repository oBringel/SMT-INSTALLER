new_native_installer() {
    local package_version="$VERSION" kind stage file
    case "$PLATFORM" in
        linux) kind=deb ;;
        macos) kind=dmg; if [[ "$VERSION" == 0.* ]]; then package_version="1.${VERSION#0.}"; fi ;;
        *) return 1 ;;
    esac
    ARCHIVE="$OUTPUT_DIR/$APP_NAME-$VERSION-$PLATFORM-$ARCHITECTURE.$kind"
    [[ ! -e "$ARCHIVE" && ! -L "$ARCHIVE" ]] || { echo "Installer already exists: $ARCHIVE" >&2; return 1; }
    mkdir -p "$OUTPUT_DIR"
    stage=$(mktemp -d "$ROOT/target/native.XXXXXX")
    echo "[INFO] Generating $kind installer (JPackage version $package_version)..."
    "$JPACKAGE" --type "$kind" --name "$APP_NAME" --app-version "$package_version" --input "$PACKAGE_DIR" --main-jar "$JAR_NAME" --main-class "$MAIN_CLASS" --dest "$stage" --vendor SMT
    local files=("$stage"/*."$kind")
    [[ ${#files[@]} -eq 1 && -f "${files[0]}" ]] || { echo 'Expected exactly one installer' >&2; return 1; }
    file="${files[0]}"
    mv "$file" "$ARCHIVE"
}
