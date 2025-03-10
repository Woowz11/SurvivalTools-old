param (
    [string]$ReferenceFolder,
    [string]$DifferenceFolder,
    [string]$OutputFolder = "W:\Other\SurvivalTools\Version\Compile\SHA256"
)

function Create-Manifest {
    param (
        [string]$FolderPath,
        [string]$ManifestPath
    )

    Get-ChildItem $FolderPath -Recurse | Get-FileHash | Select-Object @{Label="Path";Expression={$_.Path.Replace($FolderPath,"")}},Hash | Out-File $ManifestPath
}

# Создание манифеста для исходной директории
$referenceManifestPath = Join-Path $OutputFolder "reference_manifest.txt"
Create-Manifest -FolderPath $ReferenceFolder -ManifestPath $referenceManifestPath

# Создание манифеста для целевой директории
$differenceManifestPath = Join-Path $OutputFolder "difference_manifest.txt"
Create-Manifest -FolderPath $DifferenceFolder -ManifestPath $differenceManifestPath

# Сравнение манифестов и сохранение результатов
$diffOutputPath = Join-Path $OutputFolder "diff.txt"
Compare-Object -ReferenceObject (Get-Content $referenceManifestPath) -DifferenceObject (Get-Content $differenceManifestPath) | Out-File $diffOutputPath

Write-Output "Манифесты созданы и сравнение сохранено в $diffOutputPath"
