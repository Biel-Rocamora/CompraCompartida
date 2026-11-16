param([Parameter(Mandatory = $true)][string]$ProjectId)
$ErrorActionPreference = 'Stop'
if ($ProjectId -notmatch '^[a-z][a-z0-9-]{4,28}[a-z0-9]$' -or $ProjectId.StartsWith('demo-')) {
    throw 'Indica l’identificador real del projecte Firebase, no el projecte demo.'
}
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $projectRoot
try {
    & npx.cmd --no-install firebase deploy --project $ProjectId --only firestore
    if ($LASTEXITCODE -ne 0) { throw 'El desplegament ha fallat. Revisa la sessió de Firebase i els permisos.' }
} finally { Pop-Location }

