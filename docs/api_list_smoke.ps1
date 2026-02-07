$BASE = "http://localhost:8080"
$PASS = "123456"

function Login([string]$user){
  (Invoke-RestMethod -Method Post -Uri "$BASE/api/auth/login" `
    -Body (@{username=$user; password=$PASS} | ConvertTo-Json) `
    -ContentType "application/json").data.token
}

$tokReq = Login "requester01"
$tokWh  = Login "wh01"
$tokAdm = Login "admin"

$hReq = @{Authorization="Bearer $tokReq"}
$hWh  = @{Authorization="Bearer $tokWh"}
$hAdm = @{Authorization="Bearer $tokAdm"}

Write-Host "== Requester: mine (pagination) ==" -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE/api/requests/mine?pageNum=1&pageSize=5" -Headers $hReq | ConvertTo-Json -Depth 4

Write-Host "== Warehouse: submitted list (pagination) ==" -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE/api/requests?status=SUBMITTED&pageNum=1&pageSize=5" -Headers $hWh | ConvertTo-Json -Depth 4

Write-Host "== Admin: system logs (filters + pagination) ==" -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE/api/admin/logs/list?pageNum=1&pageSize=5&status=1" -Headers $hAdm | ConvertTo-Json -Depth 4

Write-Host "== Admin: warnings list (permission check) ==" -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE/api/warnings" -Headers $hAdm | ConvertTo-Json -Depth 4

Write-Host "Done."
