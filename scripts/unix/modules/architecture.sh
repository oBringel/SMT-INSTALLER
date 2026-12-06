detect_architecture() {
    local properties arch
    properties=$("$JAVA" -XshowSettings:properties -version 2>&1) || return 1
    arch=$(printf '%s\n' "$properties" | awk '$1 == "os.arch" && $2 == "=" {print $3; exit}')
    case "$arch" in
        amd64|x86_64) ARCHITECTURE=x64 ;;
        aarch64|arm64) ARCHITECTURE=arm64 ;;
        *) echo "Unsupported JDK architecture: $arch" >&2; return 1 ;;
    esac
    echo "[INFO] Architecture: $ARCHITECTURE"
}
