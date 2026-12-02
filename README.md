# CyberWatch

Tableau de bord de suivi des incidents de sécurité : déclaration d'incidents, niveaux de sévérité
(Critique, Élevée, Moyenne, Faible), statuts (Ouvert, En cours, Résolu), score de risque et API REST.

Mini-projet DevSecOps : pipeline CI/CD sécurisée (Gitleaks, Trivy, SonarCloud, OWASP ZAP)
et supervision (Prometheus, Grafana).

## Technologies

- Java 17, Spring Boot 3, Maven
- Thymeleaf (interface web), Spring Data JPA, base H2 en mémoire
- Docker (image non-root)

## Lancer en local

```bash
mvn clean package
java -jar target/cyberwatch.jar
```

Puis ouvrir http://localhost:8080

## Avec Docker

```bash
docker build -t <username>/cyberwatch:latest .
docker run -p 8080:8080 <username>/cyberwatch:latest
```

## API REST

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/incidents` | Liste des incidents (filtre optionnel `?severity=HIGH`) |
| GET | `/api/incidents/{id}` | Détail d'un incident |
| POST | `/api/incidents` | Créer un incident (JSON) |
| PATCH | `/api/incidents/{id}/status?status=RESOLVED` | Changer le statut |
| DELETE | `/api/incidents/{id}` | Supprimer |
| GET | `/api/stats` | Statistiques et score de risque |

Exemple de création :

```bash
curl -X POST http://localhost:8080/api/incidents \
  -H "Content-Type: application/json" \
  -d '{"title":"Scan de ports","asset":"srv-web-01","severity":"MEDIUM"}'
```

## Choix de sécurité dans le code

- Validation de toutes les entrées (`@NotBlank`, `@Size`, `@NotNull`)
- Identifiant, date et statut fixés côté serveur (protection contre le *mass assignment*)
- Console H2 désactivée, aucune stack trace renvoyée dans les erreurs
- Conteneur exécuté avec un utilisateur non-root, `.dockerignore` restrictif
