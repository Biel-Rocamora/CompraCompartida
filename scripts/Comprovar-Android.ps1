param([ValidateSet('emulatorDebug', 'liveDebug')][string]$Variant = 'emulatorDebug')
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$taskVariant = $Variant.Substring(0, 1).ToUpper() + $Variant.Substring(1)
Push-Location -LiteralPath $projectRoot
try {
    & .\gradlew.bat "test${taskVariant}UnitTest" "lint${taskVariant}" "assemble${taskVariant}"
    if ($LASTEXITCODE -ne 0) { throw 'Hi ha errors de compilació, de proves o de lint.' }
} finally { Pop-Location }
