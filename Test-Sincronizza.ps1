$ErrorActionPreference = 'Stop'
$testDir = Join-Path ([IO.Path]::GetTempPath()) ('kia-sync-test-' + [Guid]::NewGuid())
New-Item -ItemType Directory -Path $testDir | Out-Null
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Sincronizza.ps1') -Destination (Join-Path $testDir 'Sincronizza.ps1')
$testJar = Join-Path $testDir 'PianoStudio.jar'
$fixture = Join-Path $testDir 'fixture.jar'
[IO.File]::WriteAllText($testJar, 'old')
[IO.File]::WriteAllText($fixture, 'new')
$script:testHash = (Get-FileHash -LiteralPath $fixture -Algorithm SHA256).Hash
$script:testMode = 'valid'
function Invoke-RestMethod { param($Uri,$TimeoutSec,$Headers)
    if ($script:testMode -eq 'offline') { throw 'Offline simulato' }
    @{version='1.2.0';sha256=if($script:testMode -eq 'invalid'){'0'*64}else{$script:testHash}}
}
function Invoke-WebRequest { param($Uri,$OutFile,[switch]$UseBasicParsing,$TimeoutSec,$Headers) Copy-Item -LiteralPath $fixture -Destination $OutFile }
. (Join-Path $testDir 'Sincronizza.ps1') -NoLaunch
if ([IO.File]::ReadAllText($testJar) -ne 'new') { throw 'Aggiornamento valido non applicato' }
if ([IO.File]::ReadAllText((Join-Path $testDir 'PianoStudio.previous.jar')) -ne 'old') { throw 'Backup mancante' }
$script:testMode='invalid'
. (Join-Path $testDir 'Sincronizza.ps1') -NoLaunch
if ([IO.File]::ReadAllText($testJar) -ne 'new') { throw 'App alterata dopo hash non valido' }
$script:testMode='offline'
. (Join-Path $testDir 'Sincronizza.ps1') -NoLaunch
if ([IO.File]::ReadAllText($testJar) -ne 'new') { throw 'App alterata offline' }
Write-Host 'OK: aggiornamento valido, backup, hash non valido e rete assente.'
Get-ChildItem -LiteralPath $testDir -File | Remove-Item -Force
Remove-Item -LiteralPath $testDir
