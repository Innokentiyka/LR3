param([string]$BaseUrl = 'http://localhost:8080')
$ErrorActionPreference = 'Stop'
$api = "$BaseUrl/api/equipment"

function Send-Json($Method, $Url, $Data) {
    $json = $Data | ConvertTo-Json -Depth 8
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
    Invoke-RestMethod -Uri $Url -Method $Method -ContentType 'application/json; charset=utf-8' -Body $bytes
}

Write-Host '1. Create a 110 kV overhead line'
$lineData = @{
    name = 'Demo-Line'; type = 'POWER_LINE'
    params = @{
        lineType = 'OVERHEAD'; voltageClassKv = 110.0; lengthKm = 15.5
        r0OhmPerKm = 0.45; x0OhmPerKm = 0.35; transmittedPower = 5.0
    }
}
$line = Send-Json Post $api $lineData
$id = $line.id
$line | ConvertTo-Json -Depth 8

Write-Host '2. Calculate settings (four protections)'
Send-Json Post "$api/$id/calculate" @{ equivalentResistance = 0.5 } | ConvertTo-Json -Depth 8

Write-Host '3. Read saved sensitivity checks'
Invoke-RestMethod "$api/$id/sensitivity" | ConvertTo-Json -Depth 8

Write-Host '4. Update line parameters; the UUID stays the same'
$lineData.params.lengthKm = 20.0
Send-Json Put "$api/$id" $lineData | ConvertTo-Json -Depth 8

Write-Host '5. After PUT old settings are invalidated (expected HTTP 409)'
try { Invoke-RestMethod "$api/$id/protections" | ConvertTo-Json -Depth 8 }
catch {
    if ([int]$_.Exception.Response.StatusCode -ne 409) { throw }
    Write-Host 'Expected 409: calculate again after changing equipment.'
}

Write-Host '6. Weak network: the API succeeds, but some checks return passed=false'
Send-Json Post "$api/$id/calculate" @{ equivalentResistance = 100.0 } | ConvertTo-Json -Depth 8

Write-Host '7. Create and calculate a 250 MVA transformer'
$transformerData = @{
    name = 'Demo-Transformer'; type = 'TRANSFORMER'
    params = @{
        ratedPowerMva = 250.0; highVoltageKv = 110.0; lowVoltageKv = 10.0
        shortCircuitVoltagePct = 10.5; noLoadLossKw = 120.0
    }
}
$transformer = Send-Json Post $api $transformerData
Send-Json Post "$api/$($transformer.id)/calculate" @{ equivalentResistance = 0.5 } | ConvertTo-Json -Depth 8

Write-Host "Done. Created line UUID: $id"
Write-Host "Created transformer UUID: $($transformer.id)"
Write-Host 'The two demo records remain in the database for inspection.'
