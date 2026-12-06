function New-NativeInstaller
{
    param($Config, [string]$Architecture)
    $destination = Join-Path $Config.OutputDir "$( $Config.AppName )-$( $Config.Version )-windows-$Architecture.exe"
    if (Test-Path -LiteralPath $destination)
    {
        throw "Installer already exists: $destination"
    }
    New-Item -ItemType Directory -Path $Config.OutputDir -Force | Out-Null
    $stage = Join-Path $Config.Root ('target/native-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $stage | Out-Null
    Write-Host '[INFO] Generating Windows installer...'
    & $Config.JPackage --type exe --name $Config.AppName --app-version $Config.Version --input $Config.PackageDir --main-jar $Config.JarName --main-class $Config.MainClass --dest $stage --vendor SMT --win-menu --win-shortcut | Out-Host
    if ($LASTEXITCODE -ne 0)
    {
        throw 'JPackage failed.'
    }
    $files = @(Get-ChildItem -LiteralPath $stage -File -Filter '*.exe')
    if ($files.Count -ne 1)
    {
        throw 'Expected exactly one EXE installer.'
    }
    Move-Item -LiteralPath $files[0].FullName -Destination $destination -ErrorAction Stop
    return $destination
}
Export-ModuleMember -Function New-NativeInstaller
