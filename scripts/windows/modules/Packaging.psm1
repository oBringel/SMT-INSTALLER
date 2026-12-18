
function New-NativeInstaller
{
    param(
        [Parameter(Mandatory)]
        $Config,

        [Parameter(Mandatory)]
        [string]$Architecture,

        [ValidateSet('msi', 'exe')]
        [string]$InstallerType = 'exe'
    )

    $ErrorActionPreference = 'Stop'

    $fileName = "$($Config.AppName)-$($Config.Version)-windows-$Architecture.$InstallerType"

    $destination = Join-Path $Config.OutputDir $fileName

    if (Test-Path -LiteralPath $destination)
    {
        throw "Installer already exists: $destination"
    }

    New-Item -ItemType Directory `
        -Path $Config.OutputDir -Force | Out-Null

    $stage = Join-Path $Config.Root (
        'target/native-' + [guid]::NewGuid().ToString('N')
    )

    New-Item -ItemType Directory `
        -Path $stage -Force | Out-Null

    Write-Host "[INFO] Generating Windows $InstallerType installer..."

    $jpackageArgs = @(
        '--type', $InstallerType
        '--name', $Config.AppName
        '--app-version', $Config.Version
        '--input', $Config.PackageDir
        '--main-jar', $Config.JarName
        '--main-class', $Config.MainClass
        '--dest', $stage
        '--vendor', 'SMT'

        # Original Windows configuration
        '--win-menu'
        '--win-shortcut'

        # Application icon
        '--icon'
        (Join-Path $Config.Root 'src/main/resources/images/icon-smt.ico')

        # Runtime configuration
        '--jlink-options'
        '--strip-debug --no-man-pages --no-header-files'

        # Diagnostic configuration
        '--verbose'
    )

    Write-Host "[DEBUG] JPackage arguments:"
    Write-Host ($jpackageArgs -join ' ')

    & $Config.JPackage @jpackageArgs | Out-Host

    if ($LASTEXITCODE -ne 0)
    {
        throw "JPackage failed for $InstallerType."
    }

    $files = @(
        Get-ChildItem -LiteralPath $stage `
            -File -Filter "*.$InstallerType"
    )

    if ($files.Count -ne 1)
    {
        throw "Expected exactly one $InstallerType installer."
    }

    Move-Item `
        -LiteralPath $files[0].FullName `
        -Destination $destination `
        -ErrorAction Stop

    Write-Host "[SUCCESS] Installer generated: $destination" `
        -ForegroundColor Green

    return $destination
}

Export-ModuleMember -Function New-NativeInstaller
