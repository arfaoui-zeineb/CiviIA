param(
    [string]$Service
)

$ErrorActionPreference = 'Stop'
$logDirectory = Join-Path $env:LOCALAPPDATA 'CiviIA\Logs'
New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null
$startupLog = Join-Path $logDirectory 'startup.log'

$services = @(
    [pscustomobject]@{ Name = 'discovery-server'; Directory = 'Backend\discovery-server'; Port = 8761; Wrapper = $false },
    [pscustomobject]@{ Name = 'citizen-engagement-service'; Directory = 'Backend\citizen-engagement-service'; Port = 8083; Wrapper = $true },
    [pscustomobject]@{ Name = 'infrastructure-service'; Directory = 'Backend\infrastructure-service'; Port = 8182; Wrapper = $true },
    [pscustomobject]@{ Name = 'intervention-service'; Directory = 'Backend\intervention-service'; Port = 8085; Wrapper = $true },
    [pscustomobject]@{ Name = 'municipal-communication-events-service'; Directory = 'Backend\municipal-communication-events-service'; Port = 8081; Wrapper = $true },
    [pscustomobject]@{ Name = 'report-service'; Directory = 'Backend\report-service'; Port = 8086; Wrapper = $true },
    [pscustomobject]@{ Name = 'resource-logistics-service'; Directory = 'Backend\resource-logistics-service'; Port = 8087; Wrapper = $true },
    [pscustomobject]@{ Name = 'urban-insights-prediction-service'; Directory = 'Backend\urban-insights-prediction-service'; Port = 8088; Wrapper = $true },
    [pscustomobject]@{ Name = 'api-gateway'; Directory = 'Backend\api-gateway-maven\api-gateway-maven'; Port = 8090; Wrapper = $true }
)

function Write-StartupLog {
    param([string]$Message)
    Add-Content -Path $startupLog -Value "$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') $Message"
}

function Test-LocalPort {
    param([int]$Port)
    return [bool](Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue | Select-Object -First 1)
}

function Wait-ForLocalPort {
    param(
        [int]$Port,
        [string]$Name,
        [int]$TimeoutSeconds = 180
    )
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        if (Test-LocalPort -Port $Port) {
            Write-StartupLog "$Name is listening on port $Port."
            return
        }
        Start-Sleep -Seconds 3
    }
    Write-StartupLog "ERROR: $Name did not start listening on port $Port."
    throw "$Name did not start listening on port $Port. See $startupLog and the service log."
}

if ($Service) {
    $definition = $services | Where-Object { $_.Name -eq $Service } | Select-Object -First 1
    if (-not $definition) {
        throw "Unknown service: $Service"
    }

    $repositoryRoot = Split-Path -Parent $PSScriptRoot
    Set-Location (Join-Path $repositoryRoot $definition.Directory)

    if ($Service -in @('municipal-communication-events-service', 'report-service')) {
        $secretPath = Join-Path $env:LOCALAPPDATA 'CiviIA\postgres-password.dpapi'
        if (-not (Test-Path $secretPath)) {
            throw "Encrypted PostgreSQL password is missing: $secretPath"
        }
        $securePassword = ConvertTo-SecureString (Get-Content -Raw -Path $secretPath).Trim()
        $env:DB_USER = 'postgres'
        $env:DB_PASSWORD = (New-Object System.Net.NetworkCredential('', $securePassword)).Password
    }

    if ($Service -eq 'infrastructure-service') {
        $env:SERVER_PORT = '8182'
    }

    $serviceLog = Join-Path $logDirectory "$Service.log"
    Write-StartupLog "Starting $Service."
    if ($definition.Wrapper) {
        & .\mvnw.cmd spring-boot:run *> $serviceLog
    }
    else {
        $maven = (Get-Command mvn.cmd -ErrorAction Stop).Source
        & $maven spring-boot:run *> $serviceLog
    }
    $exitCode = $LASTEXITCODE
    if ($exitCode -ne 0) {
        Write-StartupLog "ERROR: $Service exited with code $exitCode. See $serviceLog."
    }
    exit $exitCode
}

try {
    foreach ($databaseService in @('postgresql-x64-18', 'MongoDB')) {
        $serviceState = Get-Service -Name $databaseService -ErrorAction Stop
        if ($serviceState.Status -ne 'Running') {
            Start-Service -Name $databaseService
            (Get-Service -Name $databaseService).WaitForStatus('Running', (New-TimeSpan -Minutes 2))
        }
    }

    Wait-ForLocalPort -Port 5432 -Name 'PostgreSQL'
    Wait-ForLocalPort -Port 27017 -Name 'MongoDB'

    if (-not (Test-LocalPort -Port 3306)) {
        $mysqlLog = Join-Path $logDirectory 'mysql.log'
        Start-Process -FilePath 'C:\xampp\mysql\bin\mysqld.exe' `
            -ArgumentList @('--defaults-file=C:\xampp\mysql\bin\my.ini', '--standalone') `
            -WorkingDirectory 'C:\xampp' `
            -WindowStyle Hidden `
            -RedirectStandardOutput $mysqlLog `
            -RedirectStandardError (Join-Path $logDirectory 'mysql-error.log')
    }
    Wait-ForLocalPort -Port 3306 -Name 'MySQL/MariaDB'

    if (-not (Test-LocalPort -Port 8761)) {
        $discovery = $services | Where-Object { $_.Name -eq 'discovery-server' }
        $arguments = '-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File "{0}" -Service "{1}"' -f $PSCommandPath, $discovery.Name
        Start-Process -FilePath (Join-Path $PSHOME 'powershell.exe') -ArgumentList $arguments -WindowStyle Hidden
    }
    Wait-ForLocalPort -Port 8761 -Name 'Eureka'

    $applicationServices = $services | Where-Object { $_.Name -notin @('discovery-server', 'api-gateway') }
    foreach ($definition in $applicationServices) {
        if (-not (Test-LocalPort -Port $definition.Port)) {
            $arguments = '-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File "{0}" -Service "{1}"' -f $PSCommandPath, $definition.Name
            Start-Process -FilePath (Join-Path $PSHOME 'powershell.exe') -ArgumentList $arguments -WindowStyle Hidden
        }
    }
    foreach ($definition in $applicationServices) {
        Wait-ForLocalPort -Port $definition.Port -Name $definition.Name
    }

    $gateway = $services | Where-Object { $_.Name -eq 'api-gateway' }
    if (-not (Test-LocalPort -Port $gateway.Port)) {
        $arguments = '-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File "{0}" -Service "{1}"' -f $PSCommandPath, $gateway.Name
        Start-Process -FilePath (Join-Path $PSHOME 'powershell.exe') -ArgumentList $arguments -WindowStyle Hidden
    }
    Wait-ForLocalPort -Port $gateway.Port -Name 'API Gateway'
    Write-StartupLog 'All CiviIA services are ready.'
}
catch {
    Write-StartupLog "ERROR: $($_.Exception.Message)"
    throw
}
