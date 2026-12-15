# Test register endpoint
$json = @{
    username = 'testuser'
    password = 'testpass123'
    email = 'test@example.com'
    phone = '+79991234567'
    role = 'USER'
} | ConvertTo-Json

Write-Host "Request body:"
Write-Host $json

# Test without auth
Write-Host "`n=== Test 1: Without Authorization ==="
try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/register' -Method POST -Body $json -ContentType 'application/json' -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}

# Test with auth
Write-Host "`n=== Test 2: With Authorization ==="
try {
    $credentials = [System.Text.Encoding]::ASCII.GetBytes('postgres:Password123')
    $encoded = [Convert]::ToBase64String($credentials)
    $headers = @{Authorization = "Basic $encoded"}
    
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/register' -Method POST -Body $json -ContentType 'application/json' -Headers $headers -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}
