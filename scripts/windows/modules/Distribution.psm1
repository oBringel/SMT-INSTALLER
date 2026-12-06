function New-DistributionArchive
{
    param($Config, [string]$Architecture)
    $base = "smt-installer-$( $Config.Version )-$( $Config.Platform )-$Architecture"
    if ($Config.Platform -eq 'windows')
    {
        $archive = Join-Path $Config.OutputDir "$base.zip"
        Compress-Archive -LiteralPath $Config.AppImage -DestinationPath $archive -Force
    }
    else
    {
        $archive = Join-Path $Config.OutputDir "$base.tar.gz"
        & tar -czf $archive -C $Config.OutputDir (Split-Path -Leaf $Config.AppImage)
        if ($LASTEXITCODE -ne 0)
        {
            throw 'Archive creation failed.'
        }
    }
    if (!(Test-Path -LiteralPath $archive -PathType Leaf) -or (Get-Item -LiteralPath $archive).Length -eq 0)
    {
        throw 'Archive missing or empty.'
    }
    return $archive
}
Export-ModuleMember -Function New-DistributionArchive
