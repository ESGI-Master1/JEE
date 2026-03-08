# Spring Products API

API REST de gestion de produits, categories et commandes realisee avec Spring Boot, JPA et PostgreSQL.

## Framework utilise

- Spring Boot (Spring MVC + Validation + Data JPA)
- Choix: ecosysteme rapide pour API REST, injection de dependances, validation et gestion d'erreurs centralisee.

## Architecture

Le projet est structure en couches:

- `controller`: endpoints HTTP REST
- `service`: logique metier et transactions
- `repository`: interfaces + implementations JPA (EntityManager)
- `model`: entites JPA
- `handler/exception`: gestion d'erreurs JSON
- `validation`: contraintes personnalisees (`@ValidSKU`, `@ValidPrice`, `@ValidDateRange`)

## Prerequis

- Docker + Docker Compose

## Lancer le projet

```bash
docker compose up -d
```

Suivre les logs:

```bash
docker compose logs -f app
```

Arreter:

```bash
docker compose down
```

## URLs utiles

- API base: `http://localhost:8081/api`
- API versionnee: `http://localhost:8081/api/v1`
- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Endpoints principaux

### Products

- `GET /api/v1/products`
- `GET /api/v1/products?page=0&size=10` (pagination)
- `GET /api/v1/products/{id}`
- `POST /api/v1/products`
- `PUT /api/v1/products/{id}`
- `PATCH /api/v1/products/{id}/stock?quantity=5`
- `DELETE /api/v1/products/{id}`
- `GET /api/v1/products/stats/categories`

### Categories

- `GET /api/v1/categories`
- `GET /api/v1/categories/{id}`
- `POST /api/v1/categories`
- `DELETE /api/v1/categories/{id}`
- `GET /api/v1/categories/demo/n-plus-one`
- `GET /api/v1/categories/demo/optimized`

### Orders

- `GET /api/v1/orders`
- `GET /api/v1/orders/{id}`
- `POST /api/v1/orders`
- `PATCH /api/v1/orders/{id}/status`

## Erreurs gerees

Format JSON uniforme:

- `400` validation/parametres invalides
- `404` ressource introuvable
- `409` conflit metier (ex: SKU duplique)
- `500` erreur interne

## Exemples payloads

### POST /api/v1/categories

```json
{
  "name": "Informatique",
  "description": "Materiel et composants"
}
```

### POST /api/v1/products

```json
{
  "name": "SSD 1To",
  "sku": "SSD001",
  "description": "Disque NVMe",
  "price": 99.99,
  "stock": 20,
  "category": { "id": 1 }
}
```

### POST /api/v1/orders

```json
{
  "customerName": "Alice Martin",
  "customerEmail": "alice@example.com",
  "productsAndQuantities": {
    "1": 2
  }
}
```

## Difficultes rencontrees et solutions

- Gestion N+1: ajout de requetes JPQL avec `JOIN FETCH`.
- Validation metier: contraintes custom (`SKU`, `price`) + `@ControllerAdvice`.
- Demonstration transaction: endpoint de rollback controle.
