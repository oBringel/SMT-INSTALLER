invoke_maven_build() {
    echo '[INFO] Building application...'
    mvn -B -ntp clean verify
}
