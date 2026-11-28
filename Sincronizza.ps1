param([int]$WaitForPid = 0, [switch]$NoLaunch, [switch]$CheckOnly)
$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$appDir = $PSScriptRoot
$manifestUrl = 'https://raw.githubusercontent.com/chiakiraa/kia-study-studio/main/version.json'
$jarUrl = 'https://raw.githubusercontent.com/chiakiraa/kia-study-studio/main/PianoStudio.jar'
$jarPath = Join-Path $appDir 'PianoStudio.jar'
$stagedPath = Join-Path $appDir 'PianoStudio.download'
$backupPath = Join-Path $appDir 'PianoStudio.previous.jar'
$mutex = New-Object Threading.Mutex($false, 'Local\KiaStudyStudioUpdate')
$locked = $false
try {
    $locked = $mutex.WaitOne(0)
    if (-not $locked) { throw 'Un aggiornamento e gia in corso.' }
    if ($WaitForPid -gt 0) { Wait-Process -Id $WaitForPid -Timeout 40 -ErrorAction SilentlyContinue }
    $manifest = Invoke-RestMethod -Uri $manifestUrl -TimeoutSec 20 -Headers @{'Cache-Control'='no-cache'}
    if ($manifest.sha256 -notmatch '^[a-fA-F0-9]{64}$') { throw 'Manifest di aggiornamento non valido.' }
    $currentHash = if (Test-Path -LiteralPath $jarPath) { (Get-FileHash -LiteralPath $jarPath -Algorithm SHA256).Hash } else { '' }
    $localVersion = [version]'0.0.0'
    try { $localVersion = [version]((Get-Content -LiteralPath (Join-Path $appDir 'version.json') -Raw | ConvertFrom-Json).version) } catch {}
    if ($currentHash -and $localVersion -gt [version]$manifest.version) { Write-Host 'La copia locale e piu recente: nessun downgrade.' }
    elseif ($currentHash -eq $manifest.sha256) { Write-Host ('App gia aggiornata: ' + $manifest.version) }
    elseif ($CheckOnly) { Write-Host ('Aggiornamento disponibile: ' + $manifest.version) }
    else {
        Invoke-WebRequest -Uri $jarUrl -OutFile $stagedPath -UseBasicParsing -TimeoutSec 60 -Headers @{'Cache-Control'='no-cache'}
        if ((Get-FileHash -LiteralPath $stagedPath -Algorithm SHA256).Hash -ne $manifest.sha256) { throw 'Verifica del download fallita. App precedente conservata; riprova.' }
        if (Test-Path -LiteralPath $jarPath) { [IO.File]::Replace($stagedPath, $jarPath, $backupPath) }
        else { Move-Item -LiteralPath $stagedPath -Destination $jarPath }
        $manifest | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $appDir 'version.json') -Encoding ascii
        Write-Host ('Sincronizzata versione ' + $manifest.version)
    }
} catch {
    Write-Warning ('Sincronizzazione non completata: ' + $_.Exception.Message)
    if (-not (Test-Path -LiteralPath $jarPath)) { throw }
} finally {
    if (Test-Path -LiteralPath $stagedPath) { Remove-Item -LiteralPath $stagedPath -Force -ErrorAction SilentlyContinue }
    if ($locked) { $mutex.ReleaseMutex() }
    $mutex.Dispose()
}
if (-not $NoLaunch -and -not $CheckOnly) {
    $javaCandidates = @((Join-Path $env:USERPROFILE '.jdks\openjdk-26.0.1\bin\javaw.exe'))
    if ($env:JAVA_HOME) { $javaCandidates += Join-Path $env:JAVA_HOME 'bin\javaw.exe' }
    $javaCandidates += 'C:\Program Files\Java\jre1.8.0_511\bin\javaw.exe'
    $javaPath = $javaCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    if (-not $javaPath) { $javaPath = (Get-Command javaw.exe -ErrorAction Stop).Source }
    Start-Process -FilePath $javaPath -ArgumentList @('-jar', ('"' + $jarPath + '"')) -WorkingDirectory $appDir -WindowStyle Hidden
}
