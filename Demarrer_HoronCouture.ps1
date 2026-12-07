# Démarre HoronCouture puis ouvre la page d'accueil dans le navigateur.
# Utilisation : clic droit sur le fichier, puis "Exécuter avec PowerShell".

Set-Location -Path $PSScriptRoot

# Lance le serveur dans sa propre fenêtre
Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "mvnw.cmd spring-boot:run"

# Attend que le serveur réponde
$adresse = "http://localhost:8080/"
$pret = $false

while (-not $pret) {
    Start-Sleep -Seconds 2
    try {
        $reponse = Invoke-WebRequest -Uri $adresse -UseBasicParsing -TimeoutSec 3
        $pret = ($reponse.StatusCode -eq 200)
    } catch {
        $pret = $false
    }
}

# Ouvre l'application
Start-Process $adresse
