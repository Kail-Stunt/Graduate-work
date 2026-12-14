# Test POST /ads exactly like frontend would
Write-Host "=== POST /ads WITHOUT auth ==="
$json = @{
    title = 'Test from Frontend'
    price = 999
    description = 'Test'
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/ads' -Method POST -Body $json -ContentType 'application/json' -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "Status: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Body: $($reader.ReadToEnd())"
}
