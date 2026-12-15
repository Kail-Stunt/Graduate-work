# Upload image via Invoke-WebRequest
Write-Host "=== Upload image ==="
$boundary = [System.Guid]::NewGuid().ToString()
$filePath = "C:\Users\Z\Downloads\Graduate-work\uploads\070dedbe-a3ad-4238-84e0-7181a9137fee.jpg"
$fileBytes = [System.IO.File]::ReadAllBytes($filePath)
$fileName = [System.IO.Path]::GetFileName($filePath)

$bodyLines = @(
    "--$boundary",
    "Content-Disposition: form-data; name=`"file`"; filename=`"$fileName`"",
    "Content-Type: image/jpeg\r",
    [System.Text.Encoding]::UTF8.GetString($fileBytes),
    "--$boundary--"
)

$body = $bodyLines -join "`r`n"

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/api/images' -Method POST -Body ([System.Text.Encoding]::UTF8.GetBytes($body)) -ContentType "multipart/form-data; boundary=$boundary" -UseBasicParsing
    Write-Host "Upload response: $($response.Content)"
} catch {
    Write-Host "Upload ERROR: $($_.Exception.Response.StatusCode.Value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.DiscardBufferedData()
    Write-Host "Response: $($reader.ReadToEnd())"
}
