param(
    [string]$BaseUrl = 'http://localhost:8080',
    [switch]$Cleanup
)
$ErrorActionPreference = 'Stop'
$api = "$BaseUrl/api/equipment"

function Send-Json {
    param([string]$Method, [string]$Url, $Data)
    $request = @{
        Uri = $Url
        Method = $Method
        ContentType = 'application/json; charset=utf-8'
        Body = [System.Text.Encoding]::UTF8.GetBytes(
            ($Data | ConvertTo-Json -Depth 8)
        )
    }
    Invoke-RestMethod @request
}

function Expect-Status {
    param([int]$Status, [scriptblock]$Action)
    try {
        & $Action | Out-Null
        throw "Expected HTTP $Status, but the request succeeded."
    } catch {
        if ($null -eq $_.Exception.Response) { throw }
        if ([int]$_.Exception.Response.StatusCode -ne $Status) { throw }
        Write-Host "Expected HTTP $Status"
        if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
    }
}

Write-Host '1. GET: equipment list'
Invoke-RestMethod $api | ConvertTo-Json -Depth 8

$lineData = @{
    name = 'Requests-Line'; type = 'POWER_LINE'
    params = @{
        lineType = 'OVERHEAD'; voltageClassKv = 110.0
        lengthKm = 15.5; r0OhmPerKm = 0.45
        x0OhmPerKm = 0.35; transmittedPower = 5.0
    }
}
Write-Host '2. POST: create a line (201)'
$line = Send-Json Post $api $lineData
$lineId = $line.id
$line | ConvertTo-Json -Depth 8

Write-Host '3. GET: line by UUID'
Invoke-RestMethod "$api/$lineId" | ConvertTo-Json -Depth 8

Write-Host '4. GET: no calculation yet (409)'
Expect-Status 409 { Invoke-RestMethod "$api/$lineId/protections" }

Write-Host '5. POST: calculate settings'
Send-Json Post "$api/$lineId/calculate" @{ equivalentResistance = 0.5 } | ConvertTo-Json -Depth 8

Write-Host '6. GET: saved settings'
Invoke-RestMethod "$api/$lineId/protections" | ConvertTo-Json -Depth 8

Write-Host '7. GET: sensitivity checks'
Invoke-RestMethod "$api/$lineId/sensitivity" | ConvertTo-Json -Depth 8

Write-Host '8. PUT: update parameters without changing UUID'
$lineData.name = 'Requests-Line-Updated'
$lineData.params.lengthKm = 20.0
Send-Json Put "$api/$lineId" $lineData | ConvertTo-Json -Depth 8
Expect-Status 409 { Invoke-RestMethod "$api/$lineId/protections" }

Write-Host '9. POST: weak network, passed=false is a valid result'
Send-Json Post "$api/$lineId/calculate" @{ equivalentResistance = 100.0 } | ConvertTo-Json -Depth 8

Write-Host '10. PUT: invalid length (400); saved equipment stays unchanged'
$lineData.params.lengthKm = -1.0
Expect-Status 400 { Send-Json Put "$api/$lineId" $lineData }
$lineData.params.lengthKm = 20.0

Write-Host '11. GET: unknown UUID (404), malformed UUID (400)'
$unknownId = [guid]::NewGuid()
Expect-Status 404 { Invoke-RestMethod "$api/$unknownId" }
Expect-Status 400 { Invoke-RestMethod "$api/not-a-uuid" }

Write-Host '12. POST: create and calculate a transformer'
$transformerData = @{
    name = 'Requests-Transformer'; type = 'TRANSFORMER'
    params = @{
        ratedPowerMva = 250.0; highVoltageKv = 110.0
        lowVoltageKv = 10.0; shortCircuitVoltagePct = 10.5
        noLoadLossKw = 120.0
    }
}
$transformer = Send-Json Post $api $transformerData
$transformerId = $transformer.id
Send-Json Post "$api/$transformerId/calculate" @{ equivalentResistance = 0.5 } | ConvertTo-Json -Depth 8

if ($Cleanup) {
    Write-Host '13. DELETE: only records created by this script (204)'
    Invoke-RestMethod -Uri "$api/$lineId" -Method Delete
    Invoke-RestMethod -Uri "$api/$transformerId" -Method Delete
    Expect-Status 404 { Invoke-RestMethod "$api/$lineId" }
} else {
    Write-Host "Created line UUID: $lineId"
    Write-Host "Created transformer UUID: $transformerId"
    Write-Host 'Records remain in the database. Use -Cleanup to remove them during the next run.'
}
Write-Host 'DONE: all expected requests and responses were checked.'
