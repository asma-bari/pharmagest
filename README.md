# PharmaGest - Gestion d'une pharmacie

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![Tests](https://img.shields.io/badge/Tests-JUnit%205%20%2B%20Mockito-success)

## Présentation

PharmaGest est une application web de **gestion d'une pharmacie** développée avec **Spring Boot** dans le cadre d'un mini-projet universitaire.

Elle permet de gérer les médicaments, de suivre les stocks, d'enregistrer les ventes et d'être alerté en cas de stock faible ou de médicament bientôt périmé. Le back-end expose une **API REST** sécurisée par Spring Security, consommée par une interface web simple en HTML / CSS / JavaScript aux couleurs d'une pharmacie.

## Objectifs du projet

- Centraliser la gestion des médicaments, des stocks et des ventes dans une seule application.
- Réduire les erreurs de gestion grâce à des contrôles automatiques (stock suffisant, médicament non périmé, données valides).
- Garder une traçabilité complète de chaque mouvement de stock.
- Prévenir les ruptures de stock et les pertes liées à la péremption.
- Mettre en pratique les principaux modules de l'écosystème Spring.

## Captures d'écran

### Accueil

Le tableau de bord affiche les chiffres clés : nombre de médicaments, valeur du stock, chiffre d'affaires du jour, alertes de stock, médicaments périmés, ainsi que le chiffre d'affaires des 7 derniers jours.

![Accueil](docs/screenshots/accueil.png)

### Gestion des médicaments

L'administrateur peut ajouter, modifier et supprimer des médicaments. La liste peut être recherchée, filtrée par catégorie et par statut, puis exportée en CSV.

![Médicaments](docs/screenshots/medicaments.png)

### Gestion du stock

Cette page permet d'enregistrer un approvisionnement, de corriger le stock après un inventaire (administrateur) et de consulter l'état du stock avec son niveau (Normal, Stock faible, Rupture). L'historique des mouvements est affiché en dessous.

![Stock](docs/screenshots/stock.png)

### Gestion des ventes

Une vente peut contenir plusieurs médicaments. Le total est calculé automatiquement, le stock est mis à jour à la validation et une vente peut être annulée depuis l'historique.

![Ventes](docs/screenshots/ventes.png)

### Alertes

Les médicaments en stock faible ou en rupture et ceux dont la péremption approche sont regroupés dans une même page.

![Alertes](docs/screenshots/alertes.png)

## Fonctionnalités principales

### Gestion des médicaments

- Création, modification et suppression (réservées à l'administrateur).
- Catégorie, description, prix unitaire, seuil d'alerte et date de péremption.
- Recherche par nom, filtres par catégorie et par statut, export CSV.

### Gestion des stocks

- État du stock avec niveau : Normal, Stock faible ou Rupture.
- Approvisionnement (entrée de stock).
- Ajustement d'inventaire (administrateur).
- Historique des mouvements : Entrée, Sortie, Ajustement, avec la date et le motif.

### Gestion des ventes

- Vente avec plusieurs lignes, regroupées automatiquement par médicament.
- Vérification du stock disponible avant validation.
- Prix copié dans la ligne de vente et total calculé automatiquement.
- Annulation d'une vente avec remise en stock.

### Alertes

- Alerte de stock faible quand la quantité est inférieure ou égale au seuil, et de rupture à 0.
- Alerte de péremption proche (30 jours par défaut, paramétrable).
- Message dans les logs à chaque vente qui fait passer un médicament sous son seuil.
- Contrôle quotidien automatique à 8 h (tâche planifiée).

### Statistiques

- Nombre de médicaments, unités en stock et valeur du stock.
- Ventes et chiffre d'affaires du jour.
- Chiffre d'affaires des 7 derniers jours.

### Sécurité

- Authentification HTTP Basic avec mots de passe chiffrés (BCrypt).
- Deux rôles : `ADMIN` et `PHARMACIEN`.

| Action | ADMIN | PHARMACIEN |
|---|:---:|:---:|
| Consulter médicaments, stock, ventes, alertes | oui | oui |
| Vendre et annuler une vente | oui | oui |
| Approvisionner le stock | oui | oui |
| Créer, modifier, supprimer un médicament | oui | non |
| Ajuster l'inventaire | oui | non |

## Règles de gestion

| N° | Règle |
|---|---|
| RG1 | Une vente est atomique : si une ligne est refusée, aucune partie de la vente n'est enregistrée. |
| RG2 | Une vente est refusée si la quantité demandée dépasse le stock disponible. |
| RG3 | Un médicament périmé ne peut pas être vendu. |
| RG4 | Le prix du médicament est copié dans la ligne de vente : une modification de prix ne change pas les anciennes ventes. |
| RG5 | Toute variation de stock crée un mouvement (Entrée, Sortie ou Ajustement). |
| RG6 | L'annulation d'une vente remet les quantités en stock, et une vente ne peut être annulée qu'une seule fois. |
| RG7 | Le stock d'un médicament ne se modifie que par approvisionnement, vente, annulation ou ajustement. |
| RG8 | Un médicament déjà utilisé dans une vente ou un mouvement ne peut pas être supprimé. |
| RG9 | Deux ventes simultanées sur le même médicament sont protégées par un verrou optimiste. |

## Compétences Spring mises en pratique

| Notion | Où la voir dans le code |
|---|---|
| Spring Boot : auto-configuration, `application.properties`, profils | `PharmaGestApplication`, `application-mysql.properties` |
| API REST : `@RestController`, `@RequestMapping`, `@PathVariable`, `@RequestParam`, `@ResponseStatus` | `controller/` |
| Injection de dépendances par constructeur, couche `@Service` | `service/` |
| Spring Data JPA : `JpaRepository`, requêtes dérivées, `@Query` (JPQL), `join fetch` | `repository/` |
| JPA / Hibernate : `@Entity`, `@OneToMany`, `@ManyToOne`, cascade, `@Version` | `model/` |
| Transactions : `@Transactional` | `VenteService` |
| Validation : `@NotBlank`, `@Min`, `@DecimalMin`, `@Valid` | `model/Medicament`, `dto/` |
| DTO avec les `record` de Java 17 | `dto/` |
| Gestion centralisée des erreurs : `@RestControllerAdvice` | `exception/GlobalExceptionHandler` |
| Spring Security : `SecurityFilterChain`, rôles, HTTP Basic, BCrypt | `config/SecurityConfig` |
| Tâche planifiée : `@Scheduled` | `AlerteService` |
| Statistiques calculées côté serveur (Streams Java) | `StatistiqueService` |
| Données de démonstration : `CommandLineRunner` | `config/DataInitializer` |
| Base H2 ou MySQL selon le profil | `application*.properties` |
| Tests : JUnit 5, Mockito, `@SpringBootTest`, MockMvc, `spring-security-test` | `src/test/` |

## Architecture du projet

```
Navigateur  ->  Controller  ->  Service  ->  Repository  ->  Base de données
              (HTTP / JSON)   (règles métier)   (Spring Data JPA)
```

```
pharmagest
│
├── docs/screenshots/            Captures d'écran du README
│
├── src/main/java/com/pharmagest
│   ├── PharmaGestApplication.java
│   ├── model/        Medicament, MouvementStock, Vente, LigneVente, TypeMouvement, StatutVente
│   ├── repository/   MedicamentRepository, MouvementStockRepository, VenteRepository
│   ├── service/      MedicamentService, StockService, VenteService, AlerteService, StatistiqueService
│   ├── controller/   Medicament, Stock, Vente, Alerte, Statistique, Auth
│   ├── dto/          Requêtes et réponses de l'API (records)
│   ├── exception/    Exceptions métier et GlobalExceptionHandler
│   └── config/       SecurityConfig, DataInitializer
│
├── src/main/resources
│   ├── static/       Interface web : index.html, css/style.css, js/app.js
│   ├── application.properties
│   └── application-mysql.properties
│
├── src/test/java     Tests unitaires et d'intégration
├── pom.xml
└── README.md
```

### Modèle de données

```
Medicament 1 --- * MouvementStock
Medicament 1 --- * LigneVente * --- 1 Vente
```

## Technologies utilisées

- Java 17
- Spring Boot 3.3 : Spring Web, Spring Data JPA, Bean Validation, Spring Security
- Hibernate
- H2 (par défaut) et MySQL
- Maven
- JUnit 5 et Mockito
- HTML, CSS et JavaScript
- Git et GitHub

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 ou plus |
| Maven | 3.8 ou plus |
| MySQL | 8.x (facultatif, H2 est utilisé par défaut) |

## Lancer l'application

1. Cloner le dépôt :

```bash
git clone <url-du-depot>
cd pharmagest
```

2. Démarrer l'application :

```bash
mvn spring-boot:run
```

3. Ouvrir : http://localhost:8080

Aucune base de données à installer : H2 est utilisée en mémoire et des médicaments de démonstration sont créés au démarrage.

### Connexion

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | Administrateur |
| `pharmacien` | `pharma123` | Pharmacien |

### Utiliser MySQL (facultatif)

1. Démarrer MySQL sur `localhost:3306`.
2. Si besoin, créer un utilisateur dédié depuis MySQL (connecté en root), en remplaçant le mot de passe :

```sql
CREATE USER IF NOT EXISTS 'pharma'@'localhost' IDENTIFIED BY 'VOTRE_MOT_DE_PASSE';
GRANT ALL PRIVILEGES ON pharmagest.* TO 'pharma'@'localhost';
FLUSH PRIVILEGES;
```

3. Renseigner l'utilisateur et le mot de passe dans `src/main/resources/application-mysql.properties`.
4. Lancer avec le profil `mysql` :

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

La base `pharmagest` et les tables sont créées automatiquement au premier démarrage (`spring.jpa.hibernate.ddl-auto=update`).

## API REST

| Méthode | URL | Rôle | Description |
|---|---|---|---|
| GET | `/api/medicaments?q=nom` | tous | Lister / rechercher |
| GET | `/api/medicaments/{id}` | tous | Détail d'un médicament |
| POST | `/api/medicaments` | ADMIN | Créer |
| PUT | `/api/medicaments/{id}` | ADMIN | Modifier |
| DELETE | `/api/medicaments/{id}` | ADMIN | Supprimer |
| GET | `/api/stock` | tous | État du stock |
| GET | `/api/stock/mouvements` | tous | Historique des mouvements |
| POST | `/api/stock/approvisionnement` | tous | Entrée de stock |
| POST | `/api/stock/ajustement` | ADMIN | Correction d'inventaire |
| GET | `/api/ventes` | tous | Historique des ventes |
| POST | `/api/ventes` | tous | Enregistrer une vente |
| POST | `/api/ventes/{id}/annuler` | tous | Annuler une vente |
| GET | `/api/statistiques` | tous | Chiffres clés et ventes des 7 derniers jours |
| GET | `/api/alertes/stock-faible` | tous | Stock faible ou rupture |
| GET | `/api/alertes/peremption?jours=30` | tous | Péremption proche |

Exemples :

```bash
curl -u pharmacien:pharma123 http://localhost:8080/api/medicaments

curl -u pharmacien:pharma123 -X POST http://localhost:8080/api/ventes \
  -H "Content-Type: application/json" \
  -d '{"lignes":[{"medicamentId":1,"quantite":3}]}'
```

Codes de réponse : 400 (données invalides), 401 (non authentifié), 403 (rôle insuffisant), 404 (introuvable), 409 (stock insuffisant ou conflit).

## Démonstration

Le scénario de démonstration est le suivant :

1. Se connecter avec le compte `admin`.
2. Consulter l'accueil et ses chiffres clés.
3. Ajouter un nouveau médicament.
4. Rechercher et filtrer la liste des médicaments, puis l'exporter en CSV.
5. Enregistrer un approvisionnement et vérifier l'historique des mouvements.
6. Créer une vente avec plusieurs médicaments.
7. Vérifier que le stock a diminué et que le chiffre d'affaires du jour a augmenté.
8. Annuler la vente et vérifier la remise en stock.
9. Consulter les alertes de stock faible et de péremption.
10. Se connecter avec le compte `pharmacien` et constater les droits limités.

## Tests

```bash
mvn test
```

- `VenteServiceTest`, `StockServiceTest` et `StatistiqueServiceTest` : tests unitaires (JUnit 5 et Mockito).
- `ApiSecuriteTest` : tests d'intégration des rôles et de la validation (MockMvc).
- `PharmaGestApplicationTests` : démarrage complet du contexte Spring.

## Remarque sur la base de données

Avec H2, les données sont stockées en mémoire et réinitialisées à chaque redémarrage. Avec MySQL, pour repartir de zéro : `DROP DATABASE pharmagest;` puis relancer l'application.

## Git

Le dossier `target/` est ignoré par Git (voir `.gitignore`). Ne jamais publier un vrai mot de passe MySQL : laisser des valeurs fictives dans `application-mysql.properties` avant de faire un commit.

## Améliorations futures

- Utilisateurs enregistrés en base et authentification par jeton JWT.
- Gestion des fournisseurs, des commandes d'achat et des lots.
- Documentation de l'API avec Swagger / OpenAPI.
- Impression des tickets de vente et export PDF.
- Graphiques de suivi plus détaillés.
- Conteneurisation avec Docker et `docker-compose` (application et MySQL).

## Réalisé par

**Asma Bari**

Étudiante en Génie Informatique

Spécialité : Développement Logiciel et Applicatif (DLA)

École Nationale des Sciences Appliquées d'Agadir (ENSA Agadir) - Année universitaire 2026-2027
