
$ErrorActionPreference = "Stop"

# Application configuration
$AppName = "SMT-Installer"
$JarName = "smt-installer.jar"
$MainClass = "org.pdv.smt.installer.Launcher"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot

$PackageDir = "target/package"

# Read project version
Write-Host "[INFO] Reading project version..."

$Version = mvn -q help:evaluate `
    "-Dexpression=project.version" `
    "-DforceStdout"

if ($LASTEXITCODE -ne 0) {
    throw "Failed to read project version."
}

$Version = ($Version -join "").Trim()

if ($Version -notmatch '^\d+\.\d+\.\d+$') {
    throw "Invalid project version: $Version"
}

$OutputDir = "dist/$Version"

Write-Host "[INFO] Version: $Version"

# Build and test
Write-Host "[INFO] Building application..."

mvn -B -ntp clean verify

if ($LASTEXITCODE -ne 0) {
    throw "Maven build failed."
}

# Copy runtime dependencies
Write-Host "[INFO] Copying runtime dependencies..."

mvn -B -ntp dependency:copy-dependencies `
    "-DincludeScope=runtime" `
    "-DoutputDirectory=target/package"

if ($LASTEXITCODE -ne 0) {
    throw "Failed to copy dependencies."
}

# Copy main JAR
Write-Host "[INFO] Copying application JAR..."

Copy-Item `
    "target/$JarName" `
    "$PackageDir/$JarName" `
    -Force

if (!(Test-Path "$PackageDir/$JarName" -PathType Leaf)) {
    throw "Application JAR not found."
}

# Prepare output directory
$AppImage = Join-Path $OutputDir $AppName

if (Test-Path $AppImage) {
    Remove-Item $AppImage -Recurse -Force
}

New-Item -ItemType Directory `
    -Force $OutputDir | Out-Null

# Generate application image
Write-Host "[INFO] Generating application image..."

jpackage `
    --type app-image `
    --name $AppName `
    --app-version $Version `
    --input $PackageDir `
    --main-jar $JarName `
    --main-class $MainClass `
    --dest $OutputDir `
    --vendor "SMT"

if ($LASTEXITCODE -ne 0) {
    throw "JPackage failed."
}

# Validate application image
Write-Host "[INFO] Validating application image..."

$Executable = "$OutputDir/$AppName/$AppName.exe"
$Runtime = "$OutputDir/$AppName/runtime"

if (!(Test-Path $Executable -PathType Leaf)) {
    throw "Executable not found."
}

if (!(Test-Path $Runtime -PathType Container)) {
    throw "Java runtime not found."
}

Write-Host "[SUCCESS] Application image generated." `
    -ForegroundColor Green

Write-Host "[INFO] Executable: $Executable"

Write-Host "[INFO] Detecting JDK architecture..."

$PreviousErrorAction = $ErrorActionPreference

try {
    $ErrorActionPreference = "Continue"

    $JavaProperties = & java -XshowSettings:properties -version 2>&1
    $JavaExitCode = $LASTEXITCODE
}
finally {
    $ErrorActionPreference = $PreviousErrorAction
}

if ($JavaExitCode -ne 0) {
    throw "Failed to detect JDK architecture."
}

$ArchitectureMatch = $JavaProperties |
        ForEach-Object { $_.ToString() } |
        Select-String '^\s*os\.arch\s*=\s*(\S+)'

if (!$ArchitectureMatch) {
    throw "JDK architecture not found."
}

$JavaArchitecture = $ArchitectureMatch.Matches[0].Groups[1].Value

$Architecture = switch ($JavaArchitecture) {
    "amd64"   { "x64" }
    "x86_64"  { "x64" }
    "aarch64" { "arm64" }
    "x86"     { "x86" }
    default   { throw "Unsupported architecture: $JavaArchitecture" }
}

Write-Host "[INFO] Architecture: $Architecture"

Write-Host "[INFO] Creating distribution archive..."

$ArchiveName = "smt-installer-$Version-windows-$Architecture.zip"

$ArchivePath = Join-Path $OutputDir $ArchiveName

Compress-Archive `
    -Path $AppImage `
    -DestinationPath $ArchivePath `
    -Force

if (!(Test-Path $ArchivePath -PathType Leaf)) {
    throw "Distribution archive not found."
}


Write-Host "[INFO] Generating SHA-256 checksum..."

$Hash = (
Get-FileHash `
        -Path $ArchivePath `
        -Algorithm SHA256
).Hash.ToLowerInvariant()

$ChecksumPath = "$ArchivePath.sha256"

"$Hash  $ArchiveName" |
        Set-Content `
        -Path $ChecksumPath `
        -Encoding ascii

Write-Host "[SUCCESS] Distribution ready."
Write-Host "[INFO] Archive: $ArchivePath"
Write-Host "[INFO] SHA-256: $Hash"


$Archive = "dist/0.2.0/smt-installer-0.2.0-windows-x64.zip"

$ExpectedHash = (
Get-Content "$Archive.sha256"
).Split(" ")[0]

$ActualHash = (
Get-FileHash $Archive -Algorithm SHA256
).Hash

if ($ExpectedHash -eq $ActualHash) {
    Write-Host "[SUCCESS] Integrity verified." -ForegroundColor Green
} else {
    throw "Checksum mismatch."
}