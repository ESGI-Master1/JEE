# Analyse Comparative — Jakarta EE vs Spring Boot

## Tableau comparatif

| Critère | Jakarta EE | Spring Boot | Observations |
|---|---|---|---|
| Configuration | `pom.xml` + serveur WildFly + `ApplicationConfig` | `pom.xml` + auto‑config + `application.properties` | Spring Boot demande moins de config serveur, Jakarta EE dépend du serveur |
| Annotations | `@ApplicationScoped`, `@Inject`, `@Path`, `@GET` | `@Service`, `@Repository`, `@RestController`, `@GetMapping` | Les annotations Spring sont plus ciblées et plus explicites |
| Démarrage | Build WAR + déploiement serveur | `mvn spring-boot:run` (standalone) | Spring démarre plus vite et plus simple |
| Packaging | WAR | JAR exécutable | Spring Boot est plus autonome |
| Serveur | WildFly requis | Tomcat embarqué | Spring n’a pas besoin d’un serveur externe |
| Hot Reload | Plus complexe | DevTools intégré | Spring Boot facilite le rechargement |
| Simplicité | Plus verbeux | Plus direct | Spring Boot réduit la configuration |

## Questions de réflexion

1. Architecture : Les deux applications ont la même structure en couches. C’est volontaire pour comparer les frameworks et garder les mêmes responsabilités.

2. Dépendances : Dans les services, on injecte l’interface `IProductRepository`. C’est important pour éviter le couplage fort et faciliter le remplacement de l’implémentation.

3. SOLID :
   - SRP : `ProductService` gère uniquement la logique métier, `ProductResource`/`ProductController` gère l’API.
   - OCP : On peut ajouter un `JpaProductRepository` sans modifier le service.
   - LSP : Toute implémentation de `IProductRepository` peut remplacer une autre sans casser l’usage.
   - ISP : L’interface repository est cohérente et centrée sur la gestion des produits.
   - DIP : Le service dépend d’une abstraction, pas d’une classe concrète.

4. Tests : On peut tester `ProductService` avec un repository en mémoire ou mocké, sans base de données.

5. Évolution vers JPA :
   - Modifier : `pom.xml` + `Product` (annotations JPA).
   - Créer : `JpaProductRepository`, `persistence.xml` (Jakarta EE) ou config JPA (Spring).
   - Ne pas toucher : `ProductService`, `ProductResource`/`ProductController`.
