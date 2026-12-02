$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$env:SPRING_PROFILES_ACTIVE = 'demo'
$env:APP_ADMIN_EMAIL = 'admin@levelup.cl'
$secret = Read-Host 'Contraseña para el administrador (mínimo 8 caracteres)' -AsSecureString
$env:APP_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
if ($env:APP_ADMIN_PASSWORD.Length -lt 8 -or $env:APP_ADMIN_PASSWORD.Length -gt 72) { throw 'La contraseña debe tener entre 8 y 72 caracteres.' }
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$jar = Join-Path $PSScriptRoot 'target\levelup-gamer-api-1.0.0.jar'
try {
    if (!(Test-Path $jar)) {
        if (!(Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Compila primero con Maven en IntelliJ o mvn clean package.' }
        mvn clean package
        if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación.' }
    }
    Write-Host 'Administrador: admin@levelup.cl. Swagger: http://localhost:8080/swagger-ui/index.html'
    Write-Host 'Tienda integrada (si compilaste frontend antes del JAR): http://localhost:8080'
    java -jar $jar
} finally {
    Remove-Item Env:APP_ADMIN_PASSWORD, Env:JWT_SECRET -ErrorAction SilentlyContinue
}
