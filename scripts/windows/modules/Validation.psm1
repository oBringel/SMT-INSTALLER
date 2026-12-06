function Test-Preflight
{
    param($Config)
    $actual = if ($IsWindows -or $env:OS -eq 'Windows_NT')
    {
        'windows'
    }
    elseif ($IsLinux)
    {
        'linux'
    }
    elseif ($IsMacOS)
    {
        'macos'
    }
    else
    {
        'unknown'
    }
    if ($actual -ne $Config.Platform)
    {
        throw "Expected $( $Config.Platform ), found $actual."
    }
    Get-Command mvn -ErrorAction Stop | Out-Null
    foreach ($tool in @($Config.Java, $Config.JPackage))
    {
        if (!(Test-Path -LiteralPath $tool -PathType Leaf))
        {
            throw "Missing JDK tool: $tool"
        }
    }
    Get-Command candle.exe, light.exe -ErrorAction Stop | Out-Null
    if (Get-Process -Name $Config.AppName -ErrorAction SilentlyContinue)
    {
        throw 'Close SMT Installer before packaging.'
    }
}
function Assert-NativeInstaller
{
    param([string]$Installer)
    if (!(Test-Path -LiteralPath $Installer -PathType Leaf) -or (Get-Item -LiteralPath $Installer).Length -eq 0)
    {
        throw 'Installer missing or empty.'
    }
}
Export-ModuleMember -Function Test-Preflight, Assert-NativeInstaller
