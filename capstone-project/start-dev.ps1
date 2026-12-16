<#
.SYNOPSIS
  一個指令同時啟動專題的後端與前端（各開一個 PowerShell 視窗，關掉視窗就停止）。

.DESCRIPTION
  後端：backend/ 的 mvn spring-boot:run（預設連本機 MySQL；加 -H2 改用記憶體資料庫）
  前端：frontend/ 的 npm run dev:api（連真後端，/api 由 Vite 代理到 http://localhost:8080）

.PARAMETER H2
  後端改用 h2 profile，不需要安裝 MySQL（資料只存在記憶體，關掉就消失）。

.EXAMPLE
  .\start-dev.ps1          # MySQL（DB_USERNAME / DB_PASSWORD 環境變數可覆蓋預設帳密）
  .\start-dev.ps1 -H2      # 不需要 MySQL
#>
param([switch]$H2)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

# --- 找 JDK：優先用已設定的 JAVA_HOME，否則找 Program Files 底下的 JDK 17 ---
$javaHome = $env:JAVA_HOME
if (-not $javaHome -or -not (Test-Path "$javaHome\bin\java.exe")) {
    $javaHome = Get-ChildItem 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java', 'C:\Program Files\Microsoft' `
        -Directory -Filter 'jdk-17*' -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $javaHome) { throw '找不到 JDK 17，請安裝或設定 JAVA_HOME。' }

# --- 找 Maven：優先用 PATH 上的 mvn，否則找 IDE 下載的 ~/.m2/wrapper/dists 底下最新版 ---
$mvn = (Get-Command mvn.cmd -ErrorAction SilentlyContinue).Source
if (-not $mvn) {
    $mvn = Get-ChildItem "$HOME\.m2\wrapper\dists" -Recurse -Filter mvn.cmd -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $mvn) { throw '找不到 Maven（mvn），請安裝 Maven 3.6.3 以上並加入 PATH。' }

# --- 8080 已被佔用就先提醒，避免後端起不來 ---
if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
    throw '8080 埠已被佔用（可能是上次啟動的後端還在跑），請先關閉再執行。'
}

# --- 前端第一次要先裝套件 ---
$npmInstall = if (Test-Path "$root\frontend\node_modules") { '' } else { 'npm install; ' }

$profileArg = if ($H2) { ' "-Dspring-boot.run.profiles=h2"' } else { '' }
$mode = if ($H2) { 'H2（記憶體資料庫）' } else { 'MySQL' }

$backendCmd = "`$env:JAVA_HOME='$javaHome'; Set-Location '$root\backend'; & '$mvn' spring-boot:run$profileArg"
$frontendCmd = "Set-Location '$root\frontend'; ${npmInstall}npm run dev:api"

Start-Process powershell -ArgumentList '-NoExit', '-Command', $backendCmd
Start-Process powershell -ArgumentList '-NoExit', '-Command', $frontendCmd

Write-Host "已開啟後端（$mode）與前端兩個視窗。" -ForegroundColor Green
Write-Host '後端 Swagger： http://localhost:8080/swagger-ui.html'
Write-Host '前端網址以前端視窗顯示為準（預設 http://localhost:5173，若被佔用 Vite 會自動換埠）'
Write-Host '示範帳號： admin@demo.com / admin1234 、 user@demo.com / user1234'
Write-Host '停止：關閉那兩個視窗（或在視窗內按 Ctrl+C）'
