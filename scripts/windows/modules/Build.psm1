function Invoke-MavenBuild
{
    Write-Host '[INFO] Building application...'
    & mvn -B -ntp clean verify
    if ($LASTEXITCODE -ne 0)
    {
        throw 'Maven build failed.'
    }
}
Export-ModuleMember -Function Invoke-MavenBuild
