function New-Checksum
{
    param([string]$Archive)
    $hash = (Get-FileHash -LiteralPath $Archive -Algorithm SHA256).Hash.ToLowerInvariant()
    "$hash  $( Split-Path -Leaf $Archive )" | Set-Content -LiteralPath "$Archive.sha256" -Encoding ascii
    Write-Host "[INFO] SHA-256: $hash"
}
function Assert-Checksum
{
    param([string]$Archive)
    $expected = ((Get-Content -LiteralPath "$Archive.sha256" -Raw).Trim() -split '\s+')[0]
    $actual = (Get-FileHash -LiteralPath $Archive -Algorithm SHA256).Hash
    if ($expected -ne $actual)
    {
        throw 'Checksum mismatch.'
    }
}
Export-ModuleMember -Function New-Checksum, Assert-Checksum
