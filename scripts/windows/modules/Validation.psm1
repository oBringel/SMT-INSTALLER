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
    if ($actual -ne 'windows')
    {
        Get-Command tar -ErrorAction Stop | Out-Null
    }
    if (Get-Process -Name $Config.AppName -ErrorAction SilentlyContinue)
    {
        throw 'Close SMT Installer before packaging.'
    }
}
function Assert-AppImage
{
    param($Config)
    switch ($Config.Platform)
    {
        'windows' {
            $exe = "$( $Config.AppName ).exe"; $runtime = 'runtime'
        }
        'linux' {
            $exe = "bin/$( $Config.AppName )"; $runtime = 'lib/runtime'
        }
        'macos' {
            $exe = "Contents/MacOS/$( $Config.AppName )"; $runtime = 'Contents/runtime'
        }
    }
    if (!(Test-Path -LiteralPath (Join-Path $Config.AppImage $exe) -PathType Leaf))
    {
        throw 'Launcher missing.'
    }
    if (!(Test-Path -LiteralPath (Join-Path $Config.AppImage $runtime) -PathType Container))
    {
        throw 'Runtime missing.'
    }
}
Export-ModuleMember -Function Test-Preflight, Assert-AppImage
