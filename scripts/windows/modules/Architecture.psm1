function Get-JdkArchitecture
{
    param($Config)
    Write-Host '[INFO] Detecting JDK architecture...'
    $previous = $ErrorActionPreference
    try
    {
        $ErrorActionPreference = 'Continue'
        $properties = & $Config.Java -XshowSettings:properties -version 2>&1
        $code = $LASTEXITCODE
    }
    finally
    {
        $ErrorActionPreference = $previous
    }
    if ($code -ne 0)
    {
        throw 'Java architecture detection failed.'
    }
    $match = $properties | ForEach-Object { $_.ToString() } | Select-String '^\s*os\.arch\s*=\s*(\S+)' | Select-Object -First 1
    if (!$match)
    {
        throw 'JDK architecture not found.'
    }
    switch ($match.Matches[0].Groups[1].Value)
    {
        'amd64' {
            'x64'
        }; 'x86_64' {
            'x64'
        }; 'aarch64' {
            'arm64'
        }; 'arm64' {
            'arm64'
        }
        default {
            throw 'Unsupported JDK architecture.'
        }
    }
}
Export-ModuleMember -Function Get-JdkArchitecture
