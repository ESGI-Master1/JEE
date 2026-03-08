# TP2 - Persistence avec JPA

## Auteur
COMBE Hugo

## Description
API REST Spring Boot avec persistence JPA sur PostgreSQL.

Fonctionnalités implémentées :
- Entités JPA : `Product`, `Category`, `Supplier`, `Order`, `OrderItem`
- Relations : `@ManyToOne`, `@OneToMany` (avec cascade/orphanRemoval sur commandes)
- Requêtes JPQL personnalisées via `EntityManager`
- Gestion transactionnelle avec `@Transactional`
- Route d'agrégation par catégorie

## Modèle de Données
Tables principales :
- `categories`
- `suppliers`
- `products` (FK vers `categories` et `suppliers`)
- `orders`
- `order_items` (FK vers `orders` et `products`)

## Lancement
L'API écoute sur le port `8081`.

Prérequis :
- Java 17
- Maven (ou wrapper `mvnw`)
- Docker Desktop (si mode Docker)

### Option 1 - Lancement local (Maven)
PostgreSQL doit être accessible sur `localhost:5432`.

Exemple Windows PowerShell :
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/productsdb"
$env:SPRING_DATASOURCE_USERNAME="admin"
$env:SPRING_DATASOURCE_PASSWORD="admin123"
.\mvnw.cmd spring-boot:run
```

### Option 2 - Lancement dockerisé
Tout est dockerisé (PostgreSQL + application) :

```powershell
docker compose up -d
docker compose logs -f app
```

Arrêt :
```powershell
docker compose down
```

## Endpoints

### Products
- `GET /api/products` : liste des produits (`?categoryId=...` optionnel)
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `PATCH /api/products/{id}/stock?quantity=...`
- `DELETE /api/products/{id}`
- `GET /api/products/stats/categories` : agrégation (`COUNT` + `AVG`) par catégorie
- `POST /api/products/demo/rollback` : test transactionnel (rollback volontaire)

### Categories
- `GET /api/categories`
- `GET /api/categories/{id}`
- `POST /api/categories`
- `DELETE /api/categories/{id}`
- `GET /api/categories/demo/n-plus-one` : démonstration N+1
- `GET /api/categories/demo/optimized` : version optimisée (`JOIN FETCH`)

### Orders
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders`
- `PATCH /api/orders/{id}/status`

## Exemples de tests
Scripts PowerShell de création de données :
- voir [curls-hydration.md](D:/Cours/4eme/JEE/TP2/curls-hydration.md)

Exemple test agrégation :
```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/api/products/stats/categories" | ConvertTo-Json -Depth 5
```

## Captures demandées (TP)
Dans le dossier `captures/` :
- `tables-postgresql.png`
- `hibernate-logs.png`
- `n+1-problem.png`
- `requetes-agregation.png`
- `tests-thunder-client.png`

## Tests Effectués
- [x] CRUD sur Product/Category/Order via endpoints REST
- [x] Vérification création de schéma PostgreSQL par Hibernate
- [x] Requête d'agrégation par catégorie
- [x] Vérification SQL dans logs Hibernate
- [x] Démonstration complète N+1 vs requête optimisée
- [x] Démonstration rollback transactionnel

## Difficultés Rencontrées
- Injection JPA : suppression de `unitName = "productsPU"` sur `@PersistenceContext` pour s'aligner avec la config Spring Boot.

## Points Clés Appris
1. Les logs Hibernate sont essentiels pour valider le mapping, les FKs et les optimisations de requêtes.
2. Les DTOs de projection sont pratiques pour exposer des requêtes d'agrégation propres côté API.
