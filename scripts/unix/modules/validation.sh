test_preflight() {
    case "$PLATFORM:$(uname -s)" in linux:Linux|macos:Darwin) ;; *) echo 'Wrong build platform' >&2; return 1 ;; esac
    command -v mvn >/dev/null
    [[ -x "$JAVA" && -x "$JPACKAGE" ]] || { echo 'Missing JDK tools' >&2; return 1; }
    if [[ "$PLATFORM" == linux ]]; then command -v sha256sum >/dev/null; command -v fakeroot >/dev/null; command -v dpkg-deb >/dev/null; else command -v shasum >/dev/null; fi
}
assert_native_installer() {
    [[ -s "$ARCHIVE" ]] || { echo 'Installer missing or empty' >&2; return 1; }
    if [[ "$PLATFORM" == linux ]]; then
        dpkg-deb --info "$ARCHIVE"
    else
        hdiutil verify "$ARCHIVE"
    fi
}
