# Livraison de colis

API REST Spring Boot pour la gestion des expéditeurs, destinataires, colis, livreurs,
véhicules, tournées, suivi et facturation.

## Prérequis

- JDK 17 ou supérieur
- MySQL 8, démarré localement
- Maven Wrapper fourni avec le dépôt

Définir les identifiants MySQL dans l'environnement avant de lancer l'application :

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "votre-mot-de-passe"
```

La base `livraisoncolis` est créée si elle n'existe pas. Pour un environnement local,
Hibernate met le schéma à jour au démarrage. Ne pas utiliser ce réglage comme stratégie
de migration en production.

## Lancement

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
./mvnw spring-boot:run
```

- Base URL : http://localhost:8089/api
- Swagger UI : http://localhost:8089/swagger-ui/index.html
- OpenAPI JSON : http://localhost:8089/v3/api-docs

L'API utilise HTTP Basic. Le profil `dev` fournit des comptes en mémoire réservés au
développement local :

| Rôle | Utilisateur | Mot de passe par défaut |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Expéditeur | `contact@techstore.tn` | `exp123` |
| Livreur | `12345678` | `liv123` |

Les mots de passe du profil `dev` peuvent être remplacés par `DEV_AUTH_ADMIN_PASSWORD`,
`DEV_AUTH_EXPEDITEUR_PASSWORD` et `DEV_AUTH_LIVREUR_PASSWORD` (respectivement
`dev.auth.admin.password`, `dev.auth.expediteur.password` et
`dev.auth.livreur.password`). Ne pas activer ce profil en production.

## Structure

Les sources Java sont sous `src/main/java/tn/fst/spring/livraisoncolis` :

- `controller/` : routes REST et codes HTTP
- `dto/` : contrats JSON de requête et de réponse
- `entity/` : entités JPA, associations et enums métier
- `repository/` : accès aux données Spring Data
- `service/` : règles métier et transactions
- `exception/` : exceptions métier et réponses d'erreur
- `config/` : sécurité et comptes de développement

`src/test/` contient les tests automatisés. `docs/` contient le jeu de données SQL et
les documents de projet. La collection Postman est dans
[`docs/postman/livraison-colis.postman_collection.json`](docs/postman/livraison-colis.postman_collection.json).

## Endpoints

Sauf indication contraire, les lectures et modifications réussies répondent `200`,
les créations `201` et les suppressions `204`. Une erreur de validation répond `400`,
un accès interdit `403`, une ressource absente `404` et une règle métier ou contrainte
d'intégrité `409`.

| Module | Méthode et endpoint | Résultat |
|---|---|---|
| Expéditeurs | `GET /expediteurs`, `GET /expediteurs/{id}` | Liste, détail |
| Expéditeurs | `POST /expediteurs`, `PUT /expediteurs/{id}`, `DELETE /expediteurs/{id}` | CRUD |
| Expéditeurs | `GET /expediteurs/recherche?motif=`, `GET /expediteurs/sans-colis` | Recherche, expéditeurs sans colis |
| Expéditeurs | `GET /expediteurs/{id}/colis`, `GET /expediteurs/{id}/factures` | Colis et factures d'un expéditeur |
| Destinataires | `GET /destinataires?nom=&ville=`, `GET /destinataires/{id}` | Liste et filtres optionnels, détail |
| Destinataires | `POST /destinataires`, `PUT /destinataires/{id}`, `DELETE /destinataires/{id}` | CRUD |
| Colis et suivi | `POST /colis` (201), `GET /colis?page=&size=`, `GET /colis/{id}` | Création, liste paginée, détail |
| Colis et suivi | `PUT /colis/{id}`, `DELETE /colis/{id}`, `PATCH /colis/{id}/statut` | Modification, suppression, changement de statut |
| Colis et suivi | `GET /colis/recherche`, `GET /colis/non-affectes`, `GET /colis/en-retard` | Recherche paginée multicritère, filtres |
| Colis et suivi | `GET /colis/{id}/suivis`, `GET /colis/suivi/{reference}` | Historique; le suivi par référence est public |
| Livreurs | `GET /livreurs`, `GET /livreurs/{id}`, `GET /livreurs/disponibles?date=` | Liste, détail, disponibilités |
| Livreurs | `POST /livreurs`, `PUT /livreurs/{id}`, `DELETE /livreurs/{id}` | CRUD |
| Véhicules | `GET /vehicules`, `GET /vehicules/{id}`, `GET /vehicules/disponibles?charge=` | Liste, détail, disponibilités |
| Véhicules | `POST /vehicules`, `PUT /vehicules/{id}`, `DELETE /vehicules/{id}` | CRUD |
| Tournées | `GET /tournees?date=`, `GET /tournees/{id}`, `POST /tournees` (201) | Liste filtrée, détail, création |
| Tournées | `PUT /tournees/{id}`, `DELETE /tournees/{id}` (204) | Modification et suppression |
| Tournées | `POST /tournees/{id}/colis/{idColis}`, `DELETE /tournees/{id}/colis/{idColis}` (204) | Affectation et retrait d'un colis |
| Tournées | `POST /tournees/{id}/demarrer`, `POST /tournees/{id}/terminer` | Démarrage et clôture |
| Factures | `GET /factures`, `GET /factures/{id}`, `POST /factures/generer?idExpediteur=&debut=&fin=` (201) | Liste, détail, génération |
| Factures | `PATCH /factures/{id}/payer`, `GET /factures/impayees`, `GET /factures/montant-impaye?idExpediteur=` | Paiement et impayés |
| Statistiques | `GET /statistiques/colis-par-statut`, `GET /statistiques/taux-livraison` | Volumes et taux de livraison |
| Statistiques | `GET /statistiques/chiffre-affaires`, `GET /statistiques/performance-livreurs` | Chiffre d'affaires et performances |

Pour `GET /colis/recherche`, les critères optionnels sont `reference`, `statut`,
`idExpediteur`, `idDestinataire`, `fragile`, `dateDebut` et `dateFin`; la pagination
utilise `page` et `size`.

## Règles de gestion

| Règle | Comportement implémenté |
|---|---|
| RG1 | Une référence de colis est générée sous la forme `COL-AAAA-nnnnnn`; une collision est régénérée. |
| RG2 | Un colis est créé au statut `ENREGISTRE` avec son premier événement de suivi. |
| RG3 | Le tarif est `5.00 + 1.50 × poids en kg + 3.00` si le colis est fragile. |
| RG4 | Les transitions suivent `StatutColis.peutPasserA`; les colis `LIVRE` et `RETOURNE` sont terminaux. |
| RG5 | Les changements de statut du colis ajoutent un événement `SuiviColis`. |
| RG6 | Seul un colis `ENREGISTRE` sans tournée peut être affecté; l'affectation se fait à une tournée `PLANIFIEE`. |
| RG7 | La charge totale d'une tournée ne peut dépasser la capacité du véhicule. |
| RG8 | La création et la modification d'une tournée vérifient la disponibilité du livreur et du véhicule à la date prévue. |
| RG9 | Un expéditeur ayant des colis ne peut pas être supprimé. |
| RG10 | À la clôture d'une tournée, les colis encore en `EN_COURS_DE_LIVRAISON` passent à `ECHEC_LIVRAISON`; les colis déjà livrés restent `LIVRE`. |
| RG11 | Une facture regroupe les colis `LIVRE` et non facturés de l'expéditeur dont la date de création est dans la période demandée. |

## Répartition de l'équipe

- Mariem : expéditeurs et facturation
- Mouldi : colis et suivi
- Mehdi : tournées et véhicules
- Elaa : livreurs, destinataires et statistiques

## Conventions Git

- Travailler sur une branche dédiée (`feature/...`, `fix/...` ou `docs/...`).
- Écrire des messages de commit courts avec un préfixe (`feat:`, `fix:`, `docs:` ou `test:`).
- Synchroniser la branche avec la branche principale avant une pull request.
- Ne jamais versionner `.env`, mots de passe ou autres secrets ; demander une revue avant fusion.

## Vérifications

```powershell
./mvnw clean package
```

Importer la collection Postman fournie et exécuter d'abord le dossier **Scénario E2E**.
La collection utilise une authentification Basic avec le compte `admin` du profil `dev`.
