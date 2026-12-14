# Test login endpoint
$credentials = [System.Text.Encoding]::ASCII.GetBytes('postgres:Password123')
$encoded = [Convert]::ToBase64String($credentials)
$headers = @{Authorization = "Basic $encoded"}

$json = @{
    username = 'postgres'
    password = 'Password123'
} | ConvertTo-Json

Write-Host "=== Test /login ==="
try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/login' -Method POST -Body $json -ContentType 'application/json' -Headers $headers -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}
