# TP1 - API REST avec Architecture en Couches

## Auteur
COMBE Hugo

## Lancement Jakarta EE
```bash
cd jakarta-products-api
mvn clean package
docker compose up -d
```

## Lancement Spring Boot
```bash
cd spring-products-api
docker compose up
```

## Tests
- Jakarta EE : http://localhost:8080/products/api/products
- Spring Boot : http://localhost:8081/api/products

## Difficultés Rencontrées
- Erreur de déploiement sur WildFly à cause d’un décalage Java (compilé en 21, serveur en 17) : passage du `pom.xml` en Java 17 puis rebuild.
- Problème de base Postgres en Docker (changement de format en v18) : correction du point de montage du volume.
- Démarrage Spring Boot sans Maven local : lancement via Docker avec une image Maven.

## Points Clés Appris
- L’architecture en couches clarifie les responsabilités et limite le couplage.
- L’injection d’interfaces facilite les tests et les évolutions (ex. passage à JPA).
- Spring Boot simplifie le démarrage avec Tomcat embarqué, Jakarta EE nécessite un serveur externe.
