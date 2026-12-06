function Get-ProjectConfiguration
{
    param([string]$Root, [ValidateSet('windows', 'linux', 'macos')][string]$Platform)
    [xml]$pom = Get-Content -LiteralPath (Join-Path $Root 'pom.xml') -Raw
    $version = [string]$pom.project.version
    if ($version -notmatch '^\d+\.\d+\.\d+$')
    {
        throw "Unsupported POM version: $version"
    }
    $jdk = if ($env:JAVA_HOME)
    {
        $env:JAVA_HOME
    }
    else
    {
        Split-Path -Parent (Split-Path -Parent (Get-Command jpackage -CommandType Application -ErrorAction Stop).Source)
    }
    $suffix = if ($Platform -eq 'windows')
    {
        '.exe'
    }
    else
    {
        ''
    }
    $out = Join-Path $Root "dist/$version"
    $name = 'SMT-Installer'
    $imageName = if ($Platform -eq 'macos')
    {
        "$name.app"
    }
    else
    {
        $name
    }
    [pscustomobject]@{
        Root = $Root; Platform = $Platform; Version = $version; AppName = $name
        JarName = 'smt-installer.jar'; MainClass = 'org.pdv.smt.installer.Launcher'
        PackageDir = Join-Path $Root 'target/package'; OutputDir = $out
        AppImage = Join-Path $out $imageName
        Java = Join-Path $jdk "bin/java$suffix"; JPackage = Join-Path $jdk "bin/jpackage$suffix"
    }
}
Export-ModuleMember -Function Get-ProjectConfiguration
