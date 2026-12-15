# Test create ad with valid data
$user = 'postgres'
$pass = 'Password123'
$credentials = [System.Text.Encoding]::ASCII.GetBytes("$user`:$pass")
$encoded = [Convert]::ToBase64String($credentials)
$headers = @{Authorization = "Basic $encoded"}

# Create ad with all required fields
$json = @{
    title = 'Test Ad Title'
    price = 1000
    description = 'Test description'
} | ConvertTo-Json

Write-Host "Request body:"
Write-Host $json
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/ads' -Method POST -Body $json -ContentType 'application/json' -Headers $headers -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}
