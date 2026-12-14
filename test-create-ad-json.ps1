# Test create ad with different content types
Write-Host "=== Test 1: POST /ads with JSON ==="
$json = @{
    title = 'Test Ad from Frontend'
    price = 5000
    description = 'Test description for frontend'
} | ConvertTo-Json

Write-Host "Body: $json"

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/ads' -Method POST -Body $json -ContentType 'application/json' -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}

Write-Host "`n=== Test 2: GET /ads to check ==="
try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/ads' -Method GET -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
}
