function Initialize-Dependencies
{
    param($Config)
    Write-Host '[INFO] Copying runtime dependencies...'
    & mvn -B -ntp dependency:copy-dependencies '-DincludeScope=runtime' "-DoutputDirectory=$( $Config.PackageDir )"
    if ($LASTEXITCODE -ne 0)
    {
        throw 'Dependency copy failed.'
    }
    $jar = Join-Path $Config.Root "target/$( $Config.JarName )"
    if (!(Test-Path -LiteralPath $jar -PathType Leaf) -or (Get-Item -LiteralPath $jar).Length -eq 0)
    {
        throw 'Main JAR missing or empty.'
    }
    Copy-Item -LiteralPath $jar -Destination $Config.PackageDir -Force
}
Export-ModuleMember -Function Initialize-Dependencies
