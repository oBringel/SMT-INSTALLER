configure_project() {
    APP_NAME=SMT-Installer
    JAR_NAME=smt-installer.jar
    MAIN_CLASS=org.pdv.smt.installer.Launcher
    VERSION=$(mvn -B -q -Dstyle.color=never help:evaluate -Dexpression=project.version -DforceStdout | sed $'s/\033\\[[0-9;]*m//g')
    [[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo 'Invalid POM version' >&2; return 1; }
    : "${JAVA_HOME:?Set JAVA_HOME to the JDK 17 directory}"
    JAVA="$JAVA_HOME/bin/java"
    JPACKAGE="$JAVA_HOME/bin/jpackage"
    export JAVA_HOME
    export PATH="$JAVA_HOME/bin:$PATH"
    PACKAGE_DIR="$ROOT/target/package"
    OUTPUT_DIR="$ROOT/dist/$VERSION"
    IMAGE_NAME="$APP_NAME"
    if [[ "$PLATFORM" == macos ]]; then IMAGE_NAME="$APP_NAME.app"; fi
    APP_IMAGE="$OUTPUT_DIR/$IMAGE_NAME"
}
