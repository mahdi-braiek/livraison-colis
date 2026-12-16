# Architecture du projet livraison-colis

## 1. Objectif et état actuel

Cette architecture décrit la cible complète de l'application sans ajouter de code aux couches encore absentes. Elle distingue explicitement ce qui existe dans le dépôt de ce qui reste à construire.

| Élément | État |
|---|---|
| Application Spring Boot, Java 17 | Présent |
| Modèle JPA : huit entités | Présent dans `entity/` |
| Énumérations de domaine | Présent dans `enums/` |
| Configuration MySQL | Présent dans `application.properties` |
| Repositories JPA | Huit interfaces `JpaRepository` présentes dans `repository/`. |
| Dossiers `service/`, `dto/`, `controller/`, `exception/` | Créés avec des marqueurs `.gitkeep` ; les classes restent à construire |
| Gestion centralisée des erreurs API | Dossier créé ; gestionnaire et exceptions restent à construire |
| Authentification et autorisations | Hors périmètre défini ; à décider avant une exposition publique |
| Migrations de schéma pour la production | À prévoir ; la configuration actuelle utilise Hibernate en mode `update` |

## 2. Vue d'ensemble

L'architecture cible sépare l'interface HTTP, les règles applicatives, l'accès aux données et le modèle métier. Une requête ne doit pas accéder directement aux entités JPA depuis un contrôleur.

```mermaid
flowchart LR
    Client["Client HTTP<br/>frontend, Postman"]
    Controller["Contrôleurs REST<br/>validation et codes HTTP"]
    Request["DTO de requête"]
    Service["Services applicatifs<br/>règles métier et transactions"]
    Repository["Repositories Spring Data JPA"]
    Entity["Entités et énumérations"]
    Database[("MySQL")]
    Response["DTO de réponse"]
    Error["Gestionnaire d'erreurs REST"]

    Client -->|JSON| Controller
    Controller --> Request
    Controller --> Service
    Service --> Repository
    Repository --> Entity
    Entity --> Database
    Service --> Response
    Response --> Controller
    Controller -->|JSON et statut HTTP| Client
    Service -. erreur métier ou ressource absente .-> Error
    Controller -. validation invalide .-> Error
    Error -->|réponse d'erreur cohérente| Client
```

Le diagramme décrit une cible : seuls l'application, les entités, les énumérations et la configuration existent actuellement.

## 3. Organisation des packages

Tous les packages Java restent sous `tn.fst.spring.livraisoncolis`, le package racine scanné par Spring Boot.

| Package | État | Responsabilité |
|---|---|---|
| `tn.fst.spring.livraisoncolis` | Présent | Démarrage de l'application. |
| `tn.fst.spring.livraisoncolis.entity` | Présent | Les huit entités JPA et leurs associations. |
| `tn.fst.spring.livraisoncolis.enums` | Présent | `StatutColis`, `TypeVehicule` et `StatutTournee`. |
| `tn.fst.spring.livraisoncolis.dto` | Dossier créé ; contenu à construire | Contrats d'entrée et de sortie de l'API, sans exposer les entités JPA. |
| `tn.fst.spring.livraisoncolis.repository` | Présent | Huit interfaces `JpaRepository`, une par entité. |
| `tn.fst.spring.livraisoncolis.service` | Dossier créé ; contenu à construire | Cas d'utilisation, orchestration et règles métier transactionnelles. |
| `tn.fst.spring.livraisoncolis.controller` | Dossier créé ; contenu à construire | Routes REST, conversion des requêtes et réponses HTTP. |
| `tn.fst.spring.livraisoncolis.exception` | Dossier créé ; contenu à construire | Exceptions métier et traduction centralisée des erreurs HTTP. |

Les contrôleurs ne contiennent ni logique métier ni accès SQL. Les repositories ne décident pas des règles métier. Les services coordonnent les opérations qui traversent plusieurs entités.

## 4. Modules fonctionnels et responsabilités

| Module | Modèle concerné | Responsabilité du service cible | Exemples de ressources REST cibles |
|---|---|---|---|
| Clients expéditeurs | `Expediteur`, `Facture`, `Colis` | Gérer les commerçants et consulter leurs colis et factures. | `/api/expediteurs` |
| Colis et destinataires | `Colis`, `Destinataire`, `SuiviColis` | Enregistrer un colis, l'associer à son expéditeur et à son destinataire, consulter son suivi. | `/api/colis`, `/api/destinataires` |
| Livreurs | `Livreur`, `Tournee` | Gérer les livreurs et leurs tournées affectées. | `/api/livreurs` |
| Véhicules | `Vehicule`, `Tournee` | Gérer les véhicules et leurs tournées affectées. | `/api/vehicules` |
| Tournées et affectations | `Tournee`, `Livreur`, `Vehicule`, `Colis` | Planifier une tournée et affecter ou retirer ses colis en respectant la capacité. | `/api/tournees` |
| Suivi et historique | `Colis`, `SuiviColis`, `StatutColis` | Faire évoluer un colis selon les transitions autorisées et conserver un événement par transition. | `/api/colis/{id}/statut`, `/api/colis/{id}/suivis` |
| Facturation | `Facture`, `Colis`, `Expediteur` | Émettre une facture pour des colis livrés du même expéditeur. | `/api/factures` |

Les routes sont des points de départ à valider avec les besoins de l'interface ; elles ne sont pas encore implémentées.

## 5. Règles métier et frontières de transaction

Les règles ci-dessous proviennent de l'énoncé et de ses précisions :

1. Un colis est rattaché à un expéditeur et un destinataire.
2. Son poids et son indicateur de fragilité sont enregistrés.
3. Son statut suit uniquement les transitions autorisées par `StatutColis`.
4. Chaque transition de statut crée une entrée `SuiviColis` appartenant au colis.
5. Une tournée porte sa date, sa zone, son statut, son livreur et son véhicule. Un colis peut être rattaché à zéro ou une tournée.
6. La charge totale d'une tournée ne dépasse pas la capacité du véhicule.
7. Une facture regroupe des colis livrés appartenant au même expéditeur ; un colis est rattaché à zéro ou une facture.

Chaque cas d'utilisation qui modifie plusieurs associations doit être une transaction de service. Par exemple, la création d'un colis et son événement initial doivent réussir ou échouer ensemble ; l'affectation à une tournée doit mettre à jour les deux côtés de la relation dans la même transaction ; la facturation doit vérifier le statut livré et l'identité de l'expéditeur avant d'associer les colis.

Les méthodes métier déjà présentes dans les entités protègent des opérations locales. Les futurs services devront aussi valider les références persistées, les règles entre plusieurs ressources et les erreurs de concurrence.

## 6. API et DTO

Les futurs contrôleurs exposent des ressources JSON. Les DTO sont séparés des entités afin de :

- ne pas exposer les proxys et associations JPA chargées paresseusement ;
- éviter les cycles de sérialisation entre les deux côtés d'une association ;
- contrôler les champs acceptés en entrée et ceux renvoyés au client ;
- appliquer les contraintes de validation avant d'appeler les services.

Les requêtes de création ou de modification portent des identifiants de relations plutôt que des graphes d'entités imbriqués. Les réponses peuvent présenter des références ou des résumés liés, sans sérialiser récursivement tout le graphe.

Les opérations REST devraient respecter les sémantiques HTTP : `GET` pour consulter, `POST` pour créer ou lancer une opération, `PUT`/`PATCH` pour modifier, et `DELETE` seulement lorsque le cycle de vie métier l'autorise. Les codes usuels sont `200`, `201`, `204`, `400`, `404` et `409`.

## 7. Persistance et relations

Le modèle comporte huit entités et les tables prévues sont :

`colis`, `destinataire`, `expediteur`, `facture`, `livreur`, `suivi_colis`, `tournee`, `vehicule`.

Les clés étrangères sont portées par les relations `ManyToOne` : `colis.expediteur_id`, `colis.destinataire_id`, `colis.tournee_id`, `colis.facture_id`, `tournee.livreur_id`, `tournee.vehicule_id`, `facture.expediteur_id` et `suivi_colis.colis_id`. Les collections `OneToMany` sont les côtés inverses avec `mappedBy` ; aucune table de jointure ni relation plusieurs-à-plusieurs n'est attendue.

`Colis` et `SuiviColis` forment une composition : l'historique dépend du colis. Les autres entités gardent leur cycle de vie indépendant ; aucune cascade ne doit être placée sur un `ManyToOne`.

Les enums sont stockées sous forme textuelle, et les associations sont chargées paresseusement. Les DTO de réponse doivent être assemblés pendant que les données nécessaires sont disponibles dans la transaction de service, puisque `open-in-view` est désactivé.

## 8. Gestion des erreurs

Le package d'exceptions cible centralise la conversion des erreurs en réponses API prévisibles :

| Situation | Réponse prévue |
|---|---|
| Paramètres ou DTO invalides | `400 Bad Request` avec les champs concernés. |
| Entité demandée absente | `404 Not Found`. |
| Transition de statut, capacité ou facture non conforme | `409 Conflict` ou `422 Unprocessable Content`, selon le contrat API retenu. |
| Conflit d'unicité ou contrainte de base | `409 Conflict`, sans exposer le SQL ni les détails internes. |
| Erreur inattendue | `500 Internal Server Error` avec un identifiant de corrélation, sans fuite de trace au client. |

Les messages techniques détaillés restent dans les journaux côté serveur ; les réponses HTTP ne doivent pas contenir de mot de passe, de requête SQL ou de trace d'exception.

## 9. Configuration, sécurité et exploitation

- La configuration actuelle cible MySQL local et Hibernate `ddl-auto=update`, adaptée au développement, pas à une évolution de schéma en production.
- Les identifiants de base de données doivent venir de variables d'environnement ou d'un gestionnaire de secrets ; aucun mot de passe réel ne doit être versionné.
- Les migrations de schéma versionnées sont à prévoir avant un déploiement partagé ou de production.
- L'authentification, les rôles et les permissions n'étant pas définis dans l'énoncé, ils restent une décision d'architecture à prendre avant toute exposition réseau.
- La journalisation doit éviter les données personnelles et les contenus sensibles des colis.
- Les métriques et contrôles de santé peuvent être ajoutés au moment du déploiement ; ils ne sont pas présents dans le périmètre actuel.

## 10. Stratégie de tests

| Niveau | Ce qu'il vérifie | Dépendance |
|---|---|---|
| Tests unitaires métier | Transitions de statut, calculs de charge, retard et règles de facturation. | Aucune base. |
| Tests de mapping/persistance | Métadonnées JPA, clés étrangères, chargement et cascade de l'historique. | Base isolée ou environnement MySQL de test. |
| Tests de service | Transactions et interactions entre repositories. | Repositories simulés ou base de test, selon le cas. |
| Tests API | Validation des DTO, routes, statuts HTTP et erreurs. | Client HTTP de test et base isolée pour les flux persistés. |
| Test d'intégration MySQL | Création du schéma vide et vérification de ses huit tables et clés étrangères. | Instance MySQL dédiée aux tests, avec identifiants fournis hors du dépôt. |

La suite ne doit jamais supprimer ni modifier une base de données personnelle ou partagée. Les vérifications de schéma doivent s'exécuter sur une base de test dédiée.
