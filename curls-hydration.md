# Requetes PowerShell pour hydrater la base et tester l'agregation

## 1) Creer des categories

```powershell
$baseUrl = "http://localhost:8081"

$body = @{ name = "Peripheriques"; description = "Claviers souris" } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/categories" -ContentType "application/json" -Body $body

$body = @{ name = "Ecrans"; description = "Moniteurs" } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/categories" -ContentType "application/json" -Body $body
```

## 2) Verifier les categories (recuperer les IDs)

```powershell
Invoke-RestMethod -Method Get -Uri "$baseUrl/api/categories"
```

## 3) Creer des produits

```powershell
$body = @{ name = "Clavier MX"; description = "Mecanique"; price = 89.99; stock = 15; category = @{ id = 1 } } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/products" -ContentType "application/json" -Body $body

$body = @{ name = "Souris Pro"; description = "Ergonomique"; price = 49.90; stock = 30; category = @{ id = 1 } } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/products" -ContentType "application/json" -Body $body

$body = @{ name = "Ecran 24"; description = "IPS"; price = 199.00; stock = 8; category = @{ id = 2 } } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/products" -ContentType "application/json" -Body $body

$body = @{ name = "Ecran 27"; description = "QHD"; price = 299.00; stock = 5; category = @{ id = 2 } } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri "$baseUrl/api/products" -ContentType "application/json" -Body $body
```

## 4) Tester la route d'agregation

```powershell
Invoke-RestMethod -Method Get -Uri "$baseUrl/api/products/stats/categories"
```

## 5) (Optionnel) Creer une commande

```powershell
$body = @{
  customerName = "Jean Dupont"
  customerEmail = "jean.dupont@example.com"
  productsAndQuantities = @{
    "1" = 2
    "3" = 1
  }
} | ConvertTo-Json -Compress

Invoke-RestMethod -Method Post -Uri "$baseUrl/api/orders" -ContentType "application/json" -Body $body
```
