$ErrorActionPreference = 'Stop'
$modules = @('Configuration', 'Architecture', 'Build', 'Dependencies', 'Validation', 'Packaging', 'Distribution', 'Integrity')
foreach ($module in $modules)
{
    Import-Module (Join-Path $PSScriptRoot "modules/$module.psm1") -Force -ErrorAction Stop
}
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Push-Location $root
try
{
    $config = Get-ProjectConfiguration -Root $root -Platform 'windows'
    Test-Preflight -Config $config
    $architecture = Get-JdkArchitecture -Config $config
    Write-Host "[INFO] Architecture: $architecture"
    Invoke-MavenBuild
    Initialize-Dependencies -Config $config
    New-AppImage -Config $config
    Assert-AppImage -Config $config
    $archive = New-DistributionArchive -Config $config -Architecture $architecture
    New-Checksum -Archive $archive
    Assert-Checksum -Archive $archive
    Write-Host "[SUCCESS] Distribution ready: $archive"
}
finally
{
    Pop-Location
}
