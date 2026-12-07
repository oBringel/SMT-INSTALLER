function Invoke-MavenBuild
{
    Write-Host '[INFO] Building Windows application...'

    & mvn -B -ntp clean verify -Pwindows

    if ($LASTEXITCODE -ne 0)
    {
        throw 'Maven build failed.'
    }

    $jar = 'target/smt-installer.jar'

    if (-not (Test-Path -LiteralPath $jar -PathType Leaf))
    {
        throw 'Application JAR not found.'
    }

    Write-Host '[INFO] Validating JAR resources...'

    $contents = & jar tf $jar

    if ($LASTEXITCODE -ne 0)
    {
        throw 'Failed to inspect JAR.'
    }

    $requiredResources = @(
        'installers/windows/AdobeAIRInstaller.exe',
        'manifest.json'
    )

    foreach ($resource in $requiredResources)
    {
        if ($contents -cnotcontains $resource)
        {
            throw "Required resource not found: $resource"
        }

        Write-Host "[SUCCESS] Resource validated: $resource"
    }

    Write-Host '[SUCCESS] Windows build validated.'
}

Export-ModuleMember -Function Invoke-MavenBuild
