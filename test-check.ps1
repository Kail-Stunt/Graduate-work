# Check users in database via API
$user = 'postgres'
$pass = 'Password123'
$credentials = [System.Text.Encoding]::ASCII.GetBytes("$user`:$pass")
$encoded = [Convert]::ToBase64String($credentials)
$headers = @{Authorization = "Basic $encoded"}

Write-Host "=== Check /users/me ==="
try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/users/me' -Method GET -Headers $headers -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Content: $($response.Content)"
} catch {
    Write-Host "ERROR: $($_.Exception.Response.StatusCode.Value__)"
    Write-Host "Full Exception: $($_.Exception.Message)"
}
