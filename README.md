# TP3 - Validation et Gestion des Erreurs

## Framework utilise
Spring Boot (Spring MVC)

## Validation Implémentée

### Contraintes Standards
- Product : `@NotBlank`, `@Size`, `@DecimalMin`, `@Digits`, `@Min`
- Category : `@NotBlank`, `@Size`
- Order : `@NotBlank`, `@Size`, `@Email`, `@NotNull`, `@DecimalMin`, `@PastOrPresent`, `@NotEmpty`
- OrderItem : `@NotNull`, `@Min`, `@Max`, `@DecimalMin`

### Contraintes Custom
- `@ValidSKU` : format `ABC123` (3 lettres majuscules + 3 chiffres)
- `@ValidPrice` : maximum 2 decimales
- `@ValidDateRange` : `deliveryDate >= orderDate` si `deliveryDate` est renseignée

## Gestion des Erreurs

### Spring Boot (@ControllerAdvice)
- `GlobalExceptionHandler` avec `@ExceptionHandler`
- Validation (`MethodArgumentNotValidException`, `BindException`, `ConstraintViolationException`) -> `400`
- Not found (`ProductNotFoundException`, `CategoryNotFoundException`, `OrderNotFoundException`) -> `404`
- Conflict (`DuplicateProductException`, `CategoryNotEmptyException`) -> `409`
- Regles metier (`InsufficientStockException`) -> `400`
- Fallback (`Exception`) -> `500`

## Réponses d'Erreur Structurées

Format retourne:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "price",
      "message": "Le prix doit être supérieur ou égal à 0.01",
      "rejectedValue": -10
    }
  ],
  "timestamp": "2026-02-26T11:30:00.230101369"
}
```

## Validations Métier Implémentées
- Verification de doublon SKU avant creation/mise a jour de produit
- Verification du stock disponible lors de la creation de commande
- Methode `decreaseStock` dans `ProductService`
- Blocage de suppression d'une categorie contenant des produits

## Tests Réalisés
- [x] Validation echouee sur les champs obligatoires
- [x] Contraintes custom fonctionnelles
- [x] Erreurs structurees en JSON
- [x] Codes HTTP adequats (400, 404, 409, 500)
- [x] Messages explicites en francais
- [x] Exceptions metier gerees globalement

## Exemples de Réponses d'Erreur

### Validation
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "sku",
      "message": "SKU invalide. Format attendu: ABC123 (3 lettres majuscules + 3 chiffres)",
      "rejectedValue": "abc12"
    }
  ]
}
```

### Not Found
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Produit non trouve avec l'ID: 123"
}
```

### Conflict
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Un produit avec le SKU 'ABC123' existe deja"
}
```

## Lancement

### Avec Docker Compose (sans Maven local)
```bash
docker compose up -d postgres
docker compose up -d --no-deps app
docker compose logs -f app
```

API disponible sur `http://localhost:8081`.

## Captures Attendues

Dans le dossier `captures/` :
- `validation-errors.png`
- `custom-constraints.png`
- `404-not-found.png`
- `409-conflict.png`
- `structured-errors.png`

