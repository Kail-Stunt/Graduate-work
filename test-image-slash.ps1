# Test image field format
$response = Invoke-RestMethod -Uri 'http://localhost:8080/users/me' -Headers @{Authorization='Basic bmV3dXNlcjpuZXdwYXNzMTIz'}
Write-Host "User image field: '$($response.image)'"

$ads = Invoke-RestMethod -Uri 'http://localhost:8080/ads'
Write-Host "`nAds image field: '$($ads.results[0].image)'"
