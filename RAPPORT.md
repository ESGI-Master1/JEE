# Rapport de Projet - Spring Products API

## 1. Presentation

Ce projet implemente une API REST de gestion de catalogue (produits, categories) et de commandes.
L'objectif est de proposer une architecture claire, une validation robuste des donnees et une gestion d'erreurs coherente.

L'application expose des endpoints CRUD, des operations metier (mise a jour de stock, changement de statut de commande),
et des endpoints techniques pour demontrer l'optimisation des acces JPA.

## 2. Architecture Technique

### 2.1 Framework Utilise

Spring Boot (Spring MVC + Validation + Data JPA).
Car monsieur le professeur a dit je cite "Vous faites pas chier utilisez spring"

### 2.2 Couches de l'Application

- Presentation: controllers REST (`controller`)
- Application: services metier (`service`)
- Domain: entites et regles de validation (`model`, `validation`)
- Infrastructure: persistance JPA (`repository`)

### 2.3 Technologies Utilisees

- Spring Boot
- PostgreSQL
- Docker / Docker Compose
- OpenAPI / Swagger UI (springdoc)

### 2.4 Modele de Donnees

Entites principales:

- `Product` (many-to-one vers `Category` et `Supplier`)
- `Category` (one-to-many vers `Product`)
- `Order` (one-to-many vers `OrderItem`)
- `OrderItem` (many-to-one vers `Order` et `Product`)

## 3. Fonctionnalites Implementees

### 3.1 CRUD

- CRUD produits
- CRUD categories (create/read/delete)
- Commandes (create/read/update status)

### 3.2 Validation

- Bean Validation: `@NotBlank`, `@Size`, `@Email`, `@Min`, `@DecimalMin`, etc.
- Contraintes custom: `@ValidSKU`, `@ValidPrice`, `@ValidDateRange`

### 3.3 Gestion des Erreurs

Gestion centralisee avec `@ControllerAdvice`:

- `400` pour validation et parametres invalides
- `404` pour ressources non trouvees
- `409` pour conflits metier
- `500` pour erreurs inattendues

### 3.4 Fonctionnalites Avancees

- Pagination sur `GET /api/v1/products?page=0&size=10`
- Versioning URL (`/api/v1/...`)
- Documentation OpenAPI via Swagger UI (`/swagger-ui.html`)
- Optimisation JPQL avec `JOIN FETCH`

## 4. Difficultes Rencontrees et Solutions

### Difficulte 1: N+1 sur les relations JPA

**Probleme**: chargements multiples lors de la lecture de categories/commandes avec collections.  
**Solution**: utilisation de requetes JPQL avec `JOIN FETCH` et endpoints de comparaison.

### Difficulte 2: Validation metier homogene

**Probleme**: messages heterogenes et erreurs non structurees.  
**Solution**: centralisation avec `GlobalExceptionHandler` et format `ErrorResponse`.

## 5. Points d'Amelioration

- Ajouter authentification/autorisation (Spring Security + JWT)
- Ajouter tests d'integration complets (controller + base)
- Ajouter rate limiting et cache HTTP
- Renforcer couverture de tests automatiques

## 6. Conclusion

Ce projet a permis de consolider la construction d'une API REST professionnelle:
architecture par couches, persistence JPA, validation avancee, gestion d'erreurs structuree et documentation OpenAPI.
