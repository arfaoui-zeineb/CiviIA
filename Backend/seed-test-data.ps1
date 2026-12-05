$ErrorActionPreference = 'Stop'

$services = @{
    communication = 'http://localhost:8081'
    citizen = 'http://localhost:8083'
    infrastructure = 'http://localhost:8182'
    intervention = 'http://localhost:8085'
    report = 'http://localhost:8086'
    logistics = 'http://localhost:8087'
}

function Get-ApiRecords {
    param([Parameter(Mandatory)][string]$Uri)

    $result = Invoke-RestMethod -Uri $Uri -Method Get -TimeoutSec 20
    foreach ($propertyName in @('content', 'items', 'data')) {
        $property = $result.PSObject.Properties[$propertyName]
        if ($property) {
            return @($property.Value)
        }
    }

    return @($result)
}

function New-ApiRecordIfMissing {
    param(
        [Parameter(Mandatory)][string]$BaseUrl,
        [Parameter(Mandatory)][string]$CollectionPath,
        [Parameter(Mandatory)][string]$MatchProperty,
        [Parameter(Mandatory)][string]$MatchValue,
        [Parameter(Mandatory)][System.Collections.IDictionary]$Body
    )

    $uri = "$BaseUrl$CollectionPath"
    foreach ($record in @(Get-ApiRecords -Uri $uri)) {
        $property = $record.PSObject.Properties[$MatchProperty]
        if ($property -and [string]$property.Value -ieq $MatchValue) {
            Write-Host "Already present: $MatchValue"
            return $record
        }
    }

    $json = ConvertTo-Json -InputObject $Body -Depth 10
    $created = Invoke-RestMethod -Uri $uri -Method Post -ContentType 'application/json' -Body $json -TimeoutSec 30
    Write-Host "Created: $MatchValue"
    return $created
}

function New-NestedApiRecord {
    param(
        [Parameter(Mandatory)][string]$Uri,
        [Parameter(Mandatory)][System.Collections.IDictionary]$Body,
        [Parameter(Mandatory)][string]$Description
    )

    $json = ConvertTo-Json -InputObject $Body -Depth 10
    $created = Invoke-RestMethod -Uri $Uri -Method Post -ContentType 'application/json' -Body $json -TimeoutSec 30
    Write-Host "Created: $Description"
    return $created
}

foreach ($service in $services.GetEnumerator()) {
    try {
        $null = Invoke-WebRequest -UseBasicParsing -Uri "$($service.Value)/v3/api-docs" -TimeoutSec 5
    }
    catch {
        throw "Service '$($service.Key)' is not available at $($service.Value). Start CiviIA before seeding test data."
    }
}

$sampleKey = 'DEMO-CIVIA-2026'

$infrastructureUrl = $services.infrastructure
$equipmentCollection = '/api/equipments?size=100'
$equipment = New-ApiRecordIfMissing `
    -BaseUrl $infrastructureUrl `
    -CollectionPath $equipmentCollection `
    -MatchProperty 'reference' `
    -MatchValue "$sampleKey-STREETLIGHT-01" `
    -Body @{
        reference = "$sampleKey-STREETLIGHT-01"
        type = 'STREET_LIGHT'
        zone = 'City-Center'
        latitude = 36.8065
        longitude = 10.1815
        status = 'IN_SERVICE'
        installationDate = '2024-06-15'
    }

$equipmentId = [string]$equipment.id
$maintenanceUri = "$infrastructureUrl/api/equipments/$equipmentId/maintenance-records"
$maintenanceRecords = @(Get-ApiRecords -Uri $maintenanceUri)
if (-not ($maintenanceRecords | Where-Object { $_.description -ceq "$sampleKey - preventive inspection" })) {
    $null = New-NestedApiRecord `
        -Uri $maintenanceUri `
        -Description 'MongoDB equipment maintenance record' `
        -Body @{
            date = (Get-Date -Format 'yyyy-MM-dd')
            description = "$sampleKey - preventive inspection"
            cost = 85.5
            interventionId = $null
        }
}
else {
    Write-Host 'Already present: maintenance record'
}

$citizenUrl = $services.citizen
$post = New-ApiRecordIfMissing `
    -BaseUrl $citizenUrl `
    -CollectionPath '/api/posts' `
    -MatchProperty 'title' `
    -MatchValue "$sampleKey - streetlight report" `
    -Body @{
        incidentId = 987654321
        authorId = 90001
        title = "$sampleKey - streetlight report"
        content = 'Residents report a streetlight that needs inspection near the city square.'
        latitude = 36.8065
        longitude = 10.1815
        categoryId = 2
    }

$interventionUrl = $services.intervention
$interventions = @(Get-ApiRecords -Uri "$interventionUrl/api/interventions")
$intervention = $interventions | Where-Object { $_.title -ceq "$sampleKey - streetlight repair" } | Select-Object -First 1
if (-not $intervention) {
    $intervention = New-NestedApiRecord `
        -Uri "$interventionUrl/api/interventions" `
        -Description 'MySQL intervention' `
        -Body @{
            incidentId = 987654321
            departmentId = 1
            title = "$sampleKey - streetlight repair"
            description = 'Preventive replacement and inspection of a streetlight in the city center.'
            plannedAt = (Get-Date).AddDays(10).ToString('yyyy-MM-ddTHH:mm:ss')
            status = 'PLANNED'
        }
}
else {
    Write-Host 'Already present: intervention'
}

$interventionId = [long]$intervention.id
$tasksUri = "$interventionUrl/api/interventions/$interventionId/tasks"
$tasks = @(Get-ApiRecords -Uri $tasksUri)
if (-not ($tasks | Where-Object { $_.description -ceq "$sampleKey - inspect electrical panel" })) {
    $null = New-NestedApiRecord `
        -Uri $tasksUri `
        -Description 'intervention task' `
        -Body @{
            description = "$sampleKey - inspect electrical panel"
            status = 'PENDING'
            dueDate = (Get-Date).AddDays(12).ToString('yyyy-MM-ddTHH:mm:ss')
        }
}

$assignmentsUri = "$interventionUrl/api/interventions/$interventionId/assignments"
$assignments = @(Get-ApiRecords -Uri $assignmentsUri)
if (-not ($assignments | Where-Object { $_.employeeId -eq 90001 })) {
    $null = New-NestedApiRecord `
        -Uri $assignmentsUri `
        -Description 'intervention employee assignment' `
        -Body @{ employeeId = 90001; role = 'Demo maintenance technician' }
}

$evidenceUri = "$interventionUrl/api/interventions/$interventionId/evidence"
$evidence = @(Get-ApiRecords -Uri $evidenceUri)
if (-not ($evidence | Where-Object { $_.description -ceq "$sampleKey - before-work photo" })) {
    $null = New-NestedApiRecord `
        -Uri $evidenceUri `
        -Description 'intervention evidence' `
        -Body @{
            imageUrl = 'https://example.com/civia-demo-streetlight.jpg'
            description = "$sampleKey - before-work photo"
        }
}

$logisticsUrl = $services.logistics
$team = New-ApiRecordIfMissing `
    -BaseUrl $logisticsUrl `
    -CollectionPath '/api/teams' `
    -MatchProperty 'name' `
    -MatchValue "$sampleKey - road maintenance team" `
    -Body @{
        name = "$sampleKey - road maintenance team"
        specialty = 'Street lighting'
        zone = 'City-Center'
        status = 'AVAILABLE'
    }

$resource = New-ApiRecordIfMissing `
    -BaseUrl $logisticsUrl `
    -CollectionPath '/api/resources' `
    -MatchProperty 'name' `
    -MatchValue "$sampleKey - lift truck" `
    -Body @{
        name = "$sampleKey - lift truck"
        type = 'VEHICLE'
        status = 'AVAILABLE'
        location = 'City-Center'
    }

$post = New-ApiRecordIfMissing `
    -BaseUrl $citizenUrl `
    -CollectionPath '/api/posts' `
    -MatchProperty 'title' `
    -MatchValue "$sampleKey - streetlight report" `
    -Body @{
        incidentId = 987654321
        authorId = 90001
        title = "$sampleKey - streetlight report"
        content = 'Residents report a streetlight that needs inspection near the city square.'
        latitude = 36.8065
        longitude = 10.1815
        categoryId = 2
    }

$postId = [long]$post.id
$confirmationsUri = "$citizenUrl/api/confirmations/post/$postId"
$confirmations = @(Get-ApiRecords -Uri $confirmationsUri)
if (-not ($confirmations | Where-Object { $_.userId -eq 90002 })) {
    $null = New-NestedApiRecord `
        -Uri "$citizenUrl/api/confirmations" `
        -Description 'citizen confirmation' `
        -Body @{ postId = $postId; userId = 90002 }
}

$commentsUri = "$citizenUrl/api/comments/post/$postId"
$comments = @(Get-ApiRecords -Uri $commentsUri)
if (-not ($comments | Where-Object { $_.content -ceq "$sampleKey - thanks for the update." })) {
    $null = New-NestedApiRecord `
        -Uri "$citizenUrl/api/comments" `
        -Description 'citizen comment' `
        -Body @{
            postId = $postId
            parentCommentId = $null
            userId = 90002
            type = 'DISCUSSION'
            rating = $null
            content = "$sampleKey - thanks for the update."
        }
}

$communicationUrl = $services.communication
$category = New-ApiRecordIfMissing `
    -BaseUrl $communicationUrl `
    -CollectionPath '/api/v1/categories?page=0&size=100' `
    -MatchProperty 'name' `
    -MatchValue "$sampleKey - City information" `
    -Body @{
        name = "$sampleKey - City information"
        description = 'CiviIA demonstration category.'
        active = $true
    }

$venue = New-ApiRecordIfMissing `
    -BaseUrl $communicationUrl `
    -CollectionPath '/api/v1/venues?page=0&size=100' `
    -MatchProperty 'name' `
    -MatchValue "$sampleKey - Municipal hall" `
    -Body @{
        name = "$sampleKey - Municipal hall"
        address = '1 Republic Square, Tunis'
        latitude = 36.8065
        longitude = 10.1815
        capacity = 80
    }

$startDate = [DateTimeOffset]::Now.AddDays(30).ToString('o')
$endDate = [DateTimeOffset]::Now.AddDays(30).AddHours(2).ToString('o')
$event = New-ApiRecordIfMissing `
    -BaseUrl $communicationUrl `
    -CollectionPath '/api/v1/events?page=0&size=100' `
    -MatchProperty 'title' `
    -MatchValue "$sampleKey - Neighborhood meeting" `
    -Body @{
        categoryId = [long]$category.id
        venueId = [long]$venue.id
        departmentId = 1
        title = "$sampleKey - Neighborhood meeting"
        description = 'Demonstration meeting to present local municipal services.'
        startDate = $startDate
        endDate = $endDate
        capacity = 60
    }

$null = New-ApiRecordIfMissing `
    -BaseUrl $communicationUrl `
    -CollectionPath '/api/v1/announcements?page=0&size=100' `
    -MatchProperty 'title' `
    -MatchValue "$sampleKey - Local services" `
    -Body @{
        categoryId = [long]$category.id
        departmentId = 1
        eventId = [long]$event.id
        title = "$sampleKey - Local services"
        content = 'Demonstration: residents can find municipal services on the CiviIA platform.'
        priority = 'NORMAL'
        expiresAt = [DateTimeOffset]::Now.AddDays(45).ToString('o')
    }

$reportUrl = $services.report
$reportCategory = New-ApiRecordIfMissing `
    -BaseUrl $reportUrl `
    -CollectionPath '/api/v1/report-categories?page=0&size=100' `
    -MatchProperty 'name' `
    -MatchValue "$sampleKey - Street furniture" `
    -Body @{ name = "$sampleKey - Street furniture" }

$null = New-ApiRecordIfMissing `
    -BaseUrl $reportUrl `
    -CollectionPath '/api/v1/reports?page=0&size=100' `
    -MatchProperty 'title' `
    -MatchValue "$sampleKey - Streetlight report" `
    -Body @{
        title = "$sampleKey - Streetlight report"
        description = 'Demonstration report to test creation and status tracking.'
        latitude = 36.8065
        longitude = 10.1815
        categoryId = [long]$reportCategory.id
        userId = 90001
        equipmentId = $null
        imageUrls = @()
    }

$urbanInsightsSql = @'
CREATE TABLE IF NOT EXISTS urban_insights_demo_samples (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sample_key VARCHAR(100) NOT NULL,
    scenario VARCHAR(100) NOT NULL,
    zone VARCHAR(100) NOT NULL,
    sample_value DECIMAL(12, 3) NOT NULL,
    unit VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_urban_insights_demo_sample_key (sample_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO urban_insights_demo_samples (sample_key, scenario, zone, sample_value, unit)
VALUES
    ('DEMO-CIVIA-2026-demand', 'DEMO-CIVIA-2026 - maintenance demand', 'City-Center', 12.000, 'interventions/month'),
    ('DEMO-CIVIA-2026-lighting', 'DEMO-CIVIA-2026 - streetlight availability', 'City-Center', 94.500, 'percent operational'),
    ('DEMO-CIVIA-2026-response', 'DEMO-CIVIA-2026 - average resolution time', 'City-Center', 36.000, 'hours')
ON DUPLICATE KEY UPDATE
    scenario = VALUES(scenario),
    zone = VALUES(zone),
    sample_value = VALUES(sample_value),
    unit = VALUES(unit);
'@
$mysqlPath = 'C:\xampp\mysql\bin\mysql.exe'
& $mysqlPath --protocol=tcp -h localhost -P 3306 -u root -D urban_insights_db --execute $urbanInsightsSql
if ($LASTEXITCODE -ne 0) {
    throw "Failed to seed urban_insights_db (MySQL exit code $LASTEXITCODE)."
}
Write-Host 'Urban Insights sample data is stored in urban_insights_demo_samples.'
Write-Warning 'The Urban Insights service does not yet have domain entities or API endpoints; its SQL demo samples are not read by the application.'

Write-Host ''
Write-Host "CiviIA test data is ready. Marker: $sampleKey"
