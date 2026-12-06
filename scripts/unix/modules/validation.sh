test_preflight() {
    case "$PLATFORM:$(uname -s)" in linux:Linux|macos:Darwin) ;; *) echo 'Wrong build platform' >&2; return 1 ;; esac
    command -v mvn >/dev/null
    command -v tar >/dev/null
    [[ -x "$JAVA" && -x "$JPACKAGE" ]] || { echo 'Missing JDK tools' >&2; return 1; }
    if [[ "$PLATFORM" == linux ]]; then command -v sha256sum >/dev/null; else command -v shasum >/dev/null; fi
}
assert_app_image() {
    local launcher runtime
    if [[ "$PLATFORM" == macos ]]; then
        launcher="$APP_IMAGE/Contents/MacOS/$APP_NAME"
        runtime="$APP_IMAGE/Contents/runtime"
    else
        launcher="$APP_IMAGE/bin/$APP_NAME"
        runtime="$APP_IMAGE/lib/runtime"
    fi
    [[ -x "$launcher" && -d "$runtime" ]] || { echo 'Launcher or runtime missing' >&2; return 1; }
}
