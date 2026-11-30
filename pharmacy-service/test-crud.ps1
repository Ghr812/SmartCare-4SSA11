# =====================================================================
#  Test automatique du CRUD Pharmacy + Medicine + Swagger + Eureka
#  Lancer (pharmacy-service et Eureka demarres) :
#     powershell -ExecutionPolicy Bypass -File .\test-crud.ps1
# =====================================================================

$base    = "http://localhost:8082"
$eureka  = "http://localhost:8761"
$stamp   = Get-Date -Format "HHmmss"          # noms uniques a chaque lancement
$global:ok = 0
$global:ko = 0

function Call($method, $url, $body) {
    try {
        $params = @{ Uri = $url; Method = $method; UseBasicParsing = $true; Headers = @{ Accept = "application/json" } }
        if ($body) {
            $params.Body = [System.Text.Encoding]::UTF8.GetBytes($body)
            $params.ContentType = "application/json; charset=utf-8"
        }
        $r = Invoke-WebRequest @params
        return @{ Status = [int]$r.StatusCode; Body = $r.Content }
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
            return @{ Status = [int]$resp.StatusCode; Body = $reader.ReadToEnd() }
        }
        return @{ Status = 0; Body = $_.Exception.Message }
    }
}

function Check($label, $expected, $res) {
    if ($res.Status -eq $expected) {
        Write-Host ("[OK]    {0,-55} -> {1}" -f $label, $res.Status) -ForegroundColor Green
        $global:ok++
    } else {
        Write-Host ("[ECHEC] {0,-55} -> {1} (attendu {2})" -f $label, $res.Status, $expected) -ForegroundColor Red
        Write-Host ("        Reponse : {0}" -f $res.Body) -ForegroundColor DarkGray
        $global:ko++
    }
}

Write-Host "`n===== 0. Infrastructure =====" -ForegroundColor Cyan
Check "Swagger UI  /swagger-ui/index.html"         200 (Call GET "$base/swagger-ui/index.html")
$docs = Call GET "$base/v3/api-docs"
Check "OpenAPI     /v3/api-docs"                   200 $docs
if ($docs.Status -eq 200) {
    foreach ($p in "/api/pharmacies", "/api/pharmacies/{id}", "/api/medicines", "/api/medicines/{id}", "/api/medicines/search") {
        if ($docs.Body -like "*`"$p`"*") { Write-Host "[OK]    Swagger documente $p" -ForegroundColor Green; $global:ok++ }
        else { Write-Host "[ECHEC] Swagger ne documente pas $p" -ForegroundColor Red; $global:ko++ }
    }
}
Check "Eureka : PHARMACY-SERVICE enregistre"       200 (Call GET "$eureka/eureka/apps/PHARMACY-SERVICE")

Write-Host "`n===== 1. PHARMACY =====" -ForegroundColor Cyan
$pharmaName = "Pharmacie Test $stamp"
$res = Call POST "$base/api/pharmacies" "{`"name`":`"$pharmaName`",`"address`":`"Avenue Habib Bourguiba, Tunis`",`"phone`":`"+216 71 123 456`"}"
Check "POST   /api/pharmacies (ajouter)"           201 $res
$phId = $null
if ($res.Status -eq 201) { $phId = ($res.Body | ConvertFrom-Json).id; Write-Host "        id cree : $phId" }

Check "POST   meme nom (doublon)"                  409 (Call POST "$base/api/pharmacies" "{`"name`":`"$pharmaName`",`"address`":`"x`",`"phone`":`"+216 71 000 000`"}")
Check "POST   donnees invalides"                   400 (Call POST "$base/api/pharmacies" '{"name":"","address":"","phone":"abc"}')
Check "GET    /api/pharmacies (afficher tout)"     200 (Call GET "$base/api/pharmacies")

if ($phId) {
    Check "GET    /api/pharmacies/{id} (afficher)"     200 (Call GET "$base/api/pharmacies/$phId")
    $res = Call PUT "$base/api/pharmacies/$phId" "{`"name`":`"$pharmaName MODIF`",`"address`":`"12 Rue de Marseille, Tunis`",`"phone`":`"+216 71 999 888`"}"
    Check "PUT    /api/pharmacies/{id} (modifier)"     200 $res
    if ($res.Status -eq 200 -and ($res.Body | ConvertFrom-Json).name -eq "$pharmaName MODIF") {
        Write-Host "[OK]    la modification est bien enregistree" -ForegroundColor Green; $global:ok++
    }
    Check "PUT    donnees invalides"                   400 (Call PUT "$base/api/pharmacies/$phId" '{"name":"","address":"","phone":""}')
    Check "DELETE /api/pharmacies/{id} (supprimer)"    204 (Call DELETE "$base/api/pharmacies/$phId")
    Check "GET    apres suppression"                   404 (Call GET "$base/api/pharmacies/$phId")
}
Check "GET    id inexistant"                       404 (Call GET "$base/api/pharmacies/00000000-0000-0000-0000-000000000000")
Check "GET    id mal forme"                        400 (Call GET "$base/api/pharmacies/abc")
Check "DELETE id inexistant"                       404 (Call DELETE "$base/api/pharmacies/00000000-0000-0000-0000-000000000000")

Write-Host "`n===== 2. MEDICINE =====" -ForegroundColor Cyan
$medName = "TestMed$stamp"
$res = Call POST "$base/api/medicines" "{`"name`":`"$medName`",`"dosage`":`"1000 mg`",`"price`":3.5}"
Check "POST   /api/medicines (ajouter)"            201 $res
$mid = $null
if ($res.Status -eq 201) { $mid = ($res.Body | ConvertFrom-Json).id; Write-Host "        id cree : $mid" }

Check "POST   donnees invalides (prix 0)"          400 (Call POST "$base/api/medicines" '{"name":"","dosage":"","price":0}')
Check "GET    /api/medicines (afficher tout)"      200 (Call GET "$base/api/medicines")

$res = Call GET "$base/api/medicines/search?keyword=testmed$stamp"
Check "GET    /api/medicines/search?keyword=..."   200 $res
if ($res.Status -eq 200 -and @($res.Body | ConvertFrom-Json).Count -ge 1) {
    Write-Host "[OK]    la recherche trouve le medicament" -ForegroundColor Green; $global:ok++
} elseif ($res.Status -eq 200) {
    Write-Host "[ECHEC] la recherche ne trouve pas le medicament" -ForegroundColor Red; $global:ko++
}
Check "GET    search sans keyword"                 400 (Call GET "$base/api/medicines/search")

if ($mid) {
    Check "GET    /api/medicines/{id} (afficher)"      200 (Call GET "$base/api/medicines/$mid")
    $res = Call PUT "$base/api/medicines/$mid" "{`"name`":`"$medName`",`"dosage`":`"500 mg`",`"price`":2.8}"
    Check "PUT    /api/medicines/{id} (modifier)"      200 $res
    if ($res.Status -eq 200 -and ($res.Body | ConvertFrom-Json).dosage -eq "500 mg") {
        Write-Host "[OK]    la modification est bien enregistree" -ForegroundColor Green; $global:ok++
    }
    Check "DELETE /api/medicines/{id} (supprimer)"     204 (Call DELETE "$base/api/medicines/$mid")
    Check "GET    apres suppression"                   404 (Call GET "$base/api/medicines/$mid")
}
Check "PUT    id inexistant"                       404 (Call PUT "$base/api/medicines/00000000-0000-0000-0000-000000000000" '{"name":"X","dosage":"1 mg","price":1}')

Write-Host "`n===== RESULTAT : $global:ok reussi(s), $global:ko echec(s) =====" -ForegroundColor Yellow
