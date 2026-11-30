param([string]$Model = 'qwen2.5:3b')
$ErrorActionPreference = 'Stop'
$projectDir = Split-Path $PSScriptRoot -Parent
$portableDir = Join-Path $projectDir '.tools/ollama'
$ollamaExe = Join-Path $portableDir 'ollama.exe'
$existingConfig = Join-Path $projectDir 'config.properties'
if (Test-Path -LiteralPath $existingConfig) {
    $commandLine = Get-Content -LiteralPath $existingConfig |
        Where-Object { $_ -match '^ai\.command\s*=' } | Select-Object -Last 1
    if ($commandLine) {
        $configuredCommand = ($commandLine -replace '^ai\.command\s*=', '').Trim()
        if (Test-Path -LiteralPath $configuredCommand) { $ollamaExe = $configuredCommand }
    }
}

if (-not (Test-Path -LiteralPath $ollamaExe)) {
    $installed = Get-Command ollama -ErrorAction SilentlyContinue
    if ($installed) {
        $ollamaExe = $installed.Source
    } else {
        New-Item -ItemType Directory -Force $portableDir | Out-Null
        $archive = Join-Path $projectDir '.tools/ollama-windows-amd64.zip'
        Write-Host 'Mengunduh Ollama resmi. Unduhan runtime hanya diperlukan sekali.'
        & curl.exe -L --fail --retry 3 -o $archive 'https://github.com/ollama/ollama/releases/download/v0.40.19/ollama-windows-amd64.zip'
        if ($LASTEXITCODE -ne 0) { throw 'Unduhan Ollama gagal. Jalankan skrip lagi untuk mencoba ulang.' }
        Expand-Archive -LiteralPath $archive -DestinationPath $portableDir -Force
    }
}

try {
    $null = Invoke-RestMethod 'http://127.0.0.1:11434/api/tags' -TimeoutSec 2
} catch {
    Start-Process -FilePath $ollamaExe -ArgumentList 'serve' -WindowStyle Hidden
    $ready = $false
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        Start-Sleep -Milliseconds 500
        try {
            $null = Invoke-RestMethod 'http://127.0.0.1:11434/api/tags' -TimeoutSec 2
            $ready = $true
            break
        } catch { }
    }
    if (-not $ready) { throw 'Server Ollama belum siap pada port 11434.' }
}

Write-Host "Menyiapkan model $Model. Model yang sudah tersedia akan digunakan kembali."
$models = Invoke-RestMethod 'http://127.0.0.1:11434/api/tags' -TimeoutSec 5
if ($models.models.name -notcontains $Model) {
    & $ollamaExe pull $Model
    if ($LASTEXITCODE -ne 0) { throw 'Unduhan model gagal. Jalankan skrip kembali untuk melanjutkan.' }
}

$settings = @{
    'ai.provider' = 'ollama'
    'ai.endpoint' = 'http://127.0.0.1:11434/api/chat'
    'ai.model' = $Model
    'ai.key' = ''
    'ai.command' = $ollamaExe.Replace('\', '/')
}
$configs = @((Join-Path $projectDir 'config.properties'))
$packagedDir = Join-Path $projectDir 'dist/RetroQuest'
if (Test-Path -LiteralPath $packagedDir) { $configs += Join-Path $packagedDir 'config.properties' }
foreach ($configPath in $configs) {
    $content = if (Test-Path -LiteralPath $configPath) {
        Get-Content -LiteralPath $configPath -Raw
    } else { '' }
    foreach ($name in $settings.Keys) {
        $pattern = '(?m)^' + [regex]::Escape($name) + '\s*=.*$'
        $line = "$name=$($settings[$name])"
        if ([regex]::IsMatch($content, $pattern)) {
            $content = [regex]::Replace($content, $pattern, [System.Text.RegularExpressions.MatchEvaluator]{ param($match) $line })
        } else {
            $content += [Environment]::NewLine + $line
        }
    }
    [System.IO.File]::WriteAllText($configPath, $content, [System.Text.UTF8Encoding]::new($false))
}
Write-Host 'AI lokal siap. Buka RetroQuest lalu gunakan tombol Periksa AI.'
