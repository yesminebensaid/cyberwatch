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

Puis ouvrir http://localhost:8090

## Avec Docker

```bash
mvn clean package
docker build -t <username>/cyberwatch:latest .
docker run -p 8090:8090 <username>/cyberwatch:latest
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
curl -X POST http://localhost:8090/api/incidents \
  -H "Content-Type: application/json" \
  -d '{"title":"Scan de ports","asset":"srv-web-01","severity":"MEDIUM"}'
```

## Choix de sécurité dans le code

- Validation de toutes les entrées (`@NotBlank`, `@Size`, `@NotNull`)
- Identifiant, date et statut fixés côté serveur (protection contre le *mass assignment*)
- Console H2 désactivée, aucune stack trace renvoyée dans les erreurs
- Conteneur exécuté avec un utilisateur non-root, `.dockerignore` restrictif

## Pipeline CI/CD (GitHub Actions)

Déclenché à chaque push et pull request sur `main` (runner `ubuntu-latest`) :

1. **Gitleaks** : recherche de secrets dans tout l'historique Git (rapport `gitleaks-report`)
2. **Build Maven** : compilation, tests et couverture JaCoCo
3. **Docker** : construction de l'image puis test du conteneur (`/actuator/health`)
4. **OWASP ZAP** : scan dynamique (DAST) de l'application qui tourne (rapport `zap-report`)
5. **SonarCloud** : qualité du code, bugs, vulnérabilités et couverture des tests
6. **Trivy** : analyse des vulnérabilités de l'image (rapport `trivy-report`)
7. **Security gate** : si une faille CRITICAL est trouvée, l'image n'est pas publiée
8. **Docker Hub** : publication de l'image `<username>/cyberwatch:latest`

Secrets GitHub utilisés : `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `SONAR_TOKEN2`,
`SONAR_ORGANIZATION`, `SONAR_PROJECT_KEY`.

## Supervision (Prometheus + Grafana)

L'application expose ses métriques sur `/actuator/prometheus` : métriques JVM et HTTP,
ainsi que des métriques métier (`cyberwatch_incidents_active`, `cyberwatch_incidents_active_critical`,
`cyberwatch_risk_score`).

```bash
# 1. Lancer l'application (port 8090)
docker run -d -p 8090:8090 <username>/cyberwatch:latest

# 2. Lancer Prometheus et Grafana
cd monitoring
cp .env.example .env   # puis changer le mot de passe Grafana
docker compose up -d
```

- Prometheus : http://localhost:9090 (menu *Status > Targets* : la cible `cyberwatch` doit être *UP*)
- Grafana : http://localhost:3001. La source Prometheus et le dashboard « CyberWatch - Supervision »
  sont chargés automatiquement (dossier `monitoring/grafana/provisioning`).

Seuls les endpoints `health`, `info` et `prometheus` sont exposés : `env`, `heapdump`, `beans`… restent inaccessibles.

## Tâche supplémentaire : scan dynamique OWASP ZAP

- **Objectif** : Gitleaks, SonarCloud et Trivy analysent le code et l'image sans les exécuter.
  ZAP attaque l'application **en fonctionnement**, comme le ferait un attaquant, pour trouver
  ce que l'analyse statique ne voit pas (en-têtes de sécurité manquants, cookies mal configurés,
  fuites d'informations…).
- **Fonctionnement** : dans le pipeline, le conteneur est démarré, puis `zaproxy/action-baseline`
  parcourt l'application et lance des tests passifs. Le rapport HTML/JSON/Markdown est conservé
  dans l'artefact `zap-report`. Les règles à ignorer sont justifiées dans `.zap/rules.tsv`.
- **Démonstration** : onglet *Actions* du dépôt > dernier run > étape « OWASP ZAP baseline scan »
  et artefact `zap-report` à télécharger.

