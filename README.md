# PharmaGest - Gestion d'une pharmacie

Mini-projet ENSA Agadir (4ème année DLA). Application web Spring Boot / API REST / Spring Data JPA / H2 ou MySQL, avec une interface HTML / CSS / JavaScript.

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![Tests](https://img.shields.io/badge/Tests-JUnit%205%20%2B%20Mockito-success)

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 ou plus |
| Maven | 3.8+ |
| MySQL | 8.x (facultatif, H2 est utilisé par défaut) |

## Lancer l'application

1. Cloner le dépôt :
   ```bash
   git clone https://github.com/asma-bari/pharmagest.git
   cd pharmagest
   ```
2. Démarrer : `mvn spring-boot:run`
3. Ouvrir : http://localhost:8080

Aucune base à installer : H2 est utilisée en mémoire et des médicaments de démonstration sont créés au démarrage.

### Connexion

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | Administrateur |
| `pharmacien` | `pharma123` | Pharmacien |

### Utiliser MySQL (facultatif)

1. Démarrer MySQL sur `localhost:3306`.
2. Renseigner votre utilisateur et mot de passe dans `src/main/resources/application-mysql.properties`.
3. Lancer avec le profil `mysql` :
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

La base `pharmagest` et les tables sont créées automatiquement au premier démarrage.

## Captures d'écran

**Accueil** : chiffres clés (médicaments, valeur du stock, chiffre d'affaires, alertes).

![Accueil](docs/screenshots/accueil.png)

**Médicaments** : ajout, modification, suppression, recherche, filtres et export CSV.

![Médicaments](docs/screenshots/medicaments.png)

**Stock** : approvisionnement, ajustement d'inventaire et historique des mouvements.

![Stock](docs/screenshots/stock.png)

**Ventes** : vente multi-médicaments, total automatique, annulation possible.

![Ventes](docs/screenshots/ventes.png)

**Alertes** : stock faible, rupture et péremption proche.

![Alertes](docs/screenshots/alertes.png)

## Structure du code

```
src/main/java/com/pharmagest/
├── model/        Medicament, MouvementStock, Vente, LigneVente (entités JPA)
├── repository/   MedicamentRepository, MouvementStockRepository, VenteRepository
├── service/      MedicamentService, StockService, VenteService, AlerteService, StatistiqueService
├── controller/   Medicament, Stock, Vente, Alerte, Statistique, Auth (API REST)
├── dto/          Requêtes et réponses (records Java 17)
├── exception/    Exceptions métier, GlobalExceptionHandler
└── config/       SecurityConfig, DataInitializer
src/main/resources/static/   Interface web (index.html, css, js)
```

## Fonctionnalités (cahier des charges)

- Authentification HTTP Basic (BCrypt) avec deux rôles : `ADMIN` et `PHARMACIEN`.
- CRUD des médicaments (admin), recherche par nom, filtres par catégorie et statut, export CSV.
- Stock : approvisionnement, ajustement d'inventaire (admin), niveaux Normal / Stock faible / Rupture, historique des mouvements.
- Ventes : plusieurs lignes par vente, total calculé, vérification du stock, annulation avec remise en stock.
- Alertes : stock faible, rupture, péremption proche (30 jours), contrôle quotidien à 8 h.
- Statistiques : nombre de médicaments, valeur du stock, ventes du jour et des 7 derniers jours.
- Validation des données et gestion centralisée des erreurs (400, 401, 403, 404, 409).

## Règles de gestion

| N° | Règle |
|---|---|
| RG1 | Une vente est atomique : si une ligne est refusée, rien n'est enregistré. |
| RG2 | Vente refusée si la quantité dépasse le stock. |
| RG3 | Un médicament périmé ne peut pas être vendu. |
| RG4 | Le prix est copié dans la ligne de vente (les anciennes ventes ne changent pas). |
| RG5 | Toute variation de stock crée un mouvement. |
| RG6 | L'annulation remet le stock, et une vente ne s'annule qu'une fois. |
| RG7 | Le stock ne change que par approvisionnement, vente, annulation ou ajustement. |
| RG8 | Impossible de supprimer un médicament déjà utilisé dans une vente ou un mouvement. |
| RG9 | Deux ventes simultanées sont protégées par un verrou optimiste. |

## API REST

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/medicaments?q=nom` | tous |
| POST / PUT / DELETE | `/api/medicaments[/{id}]` | ADMIN |
| GET | `/api/stock`, `/api/stock/mouvements` | tous |
| POST | `/api/stock/approvisionnement` | tous |
| POST | `/api/stock/ajustement` | ADMIN |
| GET / POST | `/api/ventes` | tous |
| POST | `/api/ventes/{id}/annuler` | tous |
| GET | `/api/statistiques` | tous |
| GET | `/api/alertes/stock-faible`, `/api/alertes/peremption?jours=30` | tous |

Exemple :

```bash
curl -u pharmacien:pharma123 http://localhost:8080/api/medicaments
```

## Tests

```bash
mvn test
```

Tests unitaires (JUnit 5, Mockito), tests d'intégration des rôles (MockMvc) et démarrage du contexte Spring.

## Remarque sur la base de données

Avec H2, les données sont réinitialisées à chaque redémarrage. Avec MySQL, pour repartir de zéro : `DROP DATABASE pharmagest;` puis relancer l'application.

## Git

Le dossier `target/` est ignoré par Git. Ne jamais commiter un vrai mot de passe MySQL : garder des valeurs fictives dans `application-mysql.properties`.

## Réalisé par

**Asma Bari**, étudiante en Génie Informatique (spécialité DLA).

ENSA Agadir - Année universitaire 2026-2027
