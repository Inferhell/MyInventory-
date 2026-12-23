$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker no responde. Abre Docker Desktop, espera a que cargue y vuelve a intentar."
    exit 1
}
$ErrorActionPreference = "Continue"

if (-not (Test-Path .env)) { New-Item -ItemType File .env | Out-Null }
$lines = @(Get-Content .env)
foreach ($key in "DB_PASSWORD", "ADMIN_PASSWORD", "SUPERVISOR_PASSWORD", "EMPLOYEE_PASSWORD") {
    if (-not ($lines -match "^$key=.+")) {
        $value = [guid]::NewGuid().ToString("N").Substring(0, 16)
        $lines = @($lines | Where-Object { $_ -notmatch "^$key=" }) + "$key=$value"
    }
}
Set-Content -Path .env -Value $lines -Encoding ascii

Write-Host "Iniciando MyInventory (la primera vez tarda varios minutos)..."
docker compose up -d --build --wait
if ($LASTEXITCODE -ne 0) {
    Write-Host "No se pudo iniciar. Revisa el detalle con: docker compose logs"
    exit 1
}

$admin = ((Get-Content .env) -match "^ADMIN_PASSWORD=")[0] -replace "^ADMIN_PASSWORD=", ""
Write-Host ""
Write-Host "Listo:      http://localhost:5173"
Write-Host "Usuario:    admin@myinventory.com"
Write-Host "Clave:      $admin"
Write-Host "(Las demas claves estan en el archivo .env)"
Start-Process "http://localhost:5173"
