# Check if user exists via registration (should fail with "Username already exists")
$user = 'testuser1'
$pass = 'Password123'
$credentials = [System.Text.Encoding]::ASCII.GetBytes("$user`:$pass")
$encoded = [Convert]::ToBase64String($credentials)
$headers = @{Authorization = "Basic $encoded"}

$json = @{
    username = 'testuser1'
    password = 'testpass123'
    email = 'test2@example.com'
    phone = '+79991234567'
    role = 'USER'
    firstName = 'Test'
    lastName = 'User2'
} | ConvertTo-Json

Write-Host "=== Try to register existing user ==="
try {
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
