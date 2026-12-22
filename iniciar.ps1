[CmdletBinding()]
param(
    [ValidateRange(1, 65535)]
    [int]$Port = 8080
)

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

function Test-TcpEndpoint {
    param(
        [Parameter(Mandatory)][string]$HostName,
        [Parameter(Mandatory)][int]$TargetPort,
        [int]$TimeoutMilliseconds = 2500
    )

    $client = [System.Net.Sockets.TcpClient]::new()
    try {
        $connect = $client.BeginConnect($HostName, $TargetPort, $null, $null)
        if (-not $connect.AsyncWaitHandle.WaitOne($TimeoutMilliseconds)) {
            return $false
        }
        $client.EndConnect($connect)
        return $true
    }
    catch {
        return $false
    }
    finally {
        $client.Dispose()
    }
}

$databaseUrl = if ($env:WATTRON_DB_URL) {
    $env:WATTRON_DB_URL
} else {
    'jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo'
}

if ($databaseUrl -notmatch '^jdbc:mysql://([^:/?]+)(?::(\d+))?/') {
    throw 'WATTRON_DB_URL não contém uma URL MySQL válida.'
}
$dbHost = $Matches[1]
$dbPort = if ($Matches[2]) { [int]$Matches[2] } else { 3306 }

Write-Host "Verificando MySQL em ${dbHost}:${dbPort}..."
if (-not (Test-TcpEndpoint -HostName $dbHost -TargetPort $dbPort)) {
    throw "MySQL não está acessível em ${dbHost}:${dbPort}. Inicie MySQL no XAMPP e confira WATTRON_DB_URL."
}

$listener = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($listener) {
    $owner = Get-Process -Id $listener.OwningProcess -ErrorAction SilentlyContinue
    $ownerName = if ($owner) { $owner.ProcessName } else { 'processo não identificado' }
    throw "A porta $Port já está em uso pelo PID $($listener.OwningProcess) ($ownerName). Encerre apenas a aplicação identificada ou execute .\iniciar.ps1 -Port 8081."
}

if (-not (Test-Path -LiteralPath '.\mvnw.cmd')) {
    throw 'Não encontrei mvnw.cmd na raiz do projeto.'
}

Write-Host "Iniciando Wattron em http://localhost:$Port/"
Write-Host 'Mantenha este terminal aberto. Pressione Ctrl+C para encerrar o servidor.'
& .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=$Port"
exit $LASTEXITCODE
