function New-AppImage
{
    param($Config)
    if (Test-Path -LiteralPath $Config.AppImage)
    {
        Remove-Item -LiteralPath $Config.AppImage -Recurse -Force
    }
    New-Item -ItemType Directory -Path $Config.OutputDir -Force | Out-Null
    Write-Host '[INFO] Generating application image...'
    & $Config.JPackage --type app-image --name $Config.AppName --app-version $Config.Version --input $Config.PackageDir --main-jar $Config.JarName --main-class $Config.MainClass --dest $Config.OutputDir --vendor SMT
    if ($LASTEXITCODE -ne 0)
    {
        throw 'JPackage failed.'
    }
}
Export-ModuleMember -Function New-AppImage
