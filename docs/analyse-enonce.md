# Analyse de l'énoncé

## 1. Noms communs et classes retenus ou écartés

| Nom de l'énoncé | Décision | Classe ou représentation | Justification |
|---|---|---|---|
| société | Écarté comme classe | Contexte applicatif | « Une société de livraison transporte chaque jour des colis... » présente la société comme le contexte du système, sans besoin de gérer plusieurs sociétés. |
| commerçants / clients expéditeurs | Retenu | `Expediteur` | « ...des colis pour des commerçants... » et le module « Clients expéditeurs » désignent les clients qui confient les colis. |
| clients | Distingué du client expéditeur | `Destinataire` | « ...vers leurs clients » désigne les personnes qui reçoivent les colis, distinctes des commerçants expéditeurs. |
| colis | Retenu | `Colis` | « Elle veut enregistrer les colis » demande de conserver les colis comme objets métier. |
| destinataires | Retenu | `Destinataire` | Le module « Colis et destinataires » identifie explicitement les destinataires comme objets gérés. |
| livreurs | Retenu | `Livreur` | « ...organiser les tournées de ses livreurs... » demande de gérer les livreurs affectés aux tournées. |
| véhicules | Retenu | `Vehicule` | « ...et de ses véhicules » demande de gérer les véhicules affectés aux tournées. |
| tournées | Retenu | `Tournee` | « ...organiser les tournées... » et la précision « une tournée = un livreur + un véhicule + une date + des colis » définissent cette classe centrale. |
| affectations | Écarté comme classe séparée | Relations portées par `Tournee` | La précision précédente fait de `Tournee` l'objet qui porte ensemble le livreur, le véhicule, la date et les colis ; une classe d'affectation supplémentaire ferait doublon. |
| suivi / historique | Retenu | `SuiviColis` | « suivre chaque colis jusqu'à sa livraison » et « chaque changement de statut crée une ligne d'historique » imposent une classe pour chaque événement de suivi. |
| factures | Retenu | `Facture` | « ...et facturer ses clients » impose de représenter les factures ; la précision indique qu'une facture regroupe des colis livrés d'un expéditeur. |
| jour / date | Écarté comme classe | Attributs de dates | « chaque jour » et « une date » qualifient le transport et la tournée ; ils ne décrivent pas des objets métier autonomes. |
| poids, fragilité, statut, zone, capacité | Écartés comme classes | Attributs ou énumérations | Les précisions « poids et fragilité connus », « statut suit un enchaînement », « date, zone et statut » et « capacité du véhicule » les définissent comme propriétés. |

Il n'y a pas d'héritage : l'énoncé ne décrit aucune spécialisation de colis, de personne, de véhicule ou de tournée.

## 2. Attributs et contraintes

Les identifiants sont des `Long`. Les montants sont des `BigDecimal`. Les dates civiles sont des `LocalDate` et les instants d'événement sont des `LocalDateTime`. Les propriétés Java utilisent le camelCase, sans underscore.

| Classe | Attributs (type Java) | Contraintes |
|---|---|---|
| `Expediteur` | `Long id`, `String raisonSociale`, `String email`, `String telephone`, `String adresse`, `String ville`, `LocalDate dateInscription` | `email` obligatoire et unique ; raison sociale, adresse et ville obligatoires pour identifier le commerçant et acheminer ses colis. Téléphone facultatif. |
| `Destinataire` | `Long id`, `String nomDest`, `String prenomDest`, `String telephone`, `String adresse`, `String ville`, `String codePostal` | Nom, prénom, adresse, ville et code postal obligatoires pour identifier le destinataire et acheminer le colis. Téléphone facultatif. |
| `Colis` | `Long id`, `String referenceColis`, `String description`, `double poids`, `boolean fragile`, `BigDecimal montant`, `LocalDateTime dateCreation`, `LocalDate dateLivraisonPrevue`, `StatutColis statut`, `Expediteur expediteur`, `Destinataire destinataire`, `Tournee tournee`, `Facture facture`, `Set<SuiviColis> suivis` | Référence unique et obligatoire ; poids, fragilité, montant, création, échéance, statut, expéditeur et destinataire obligatoires. Description facultative. Tournée et facture facultatives (0..1 chacune). Poids strictement positif ; le montant est stocké avec deux décimales. |
| `SuiviColis` | `Long id`, `StatutColis statut`, `LocalDateTime dateEvenement`, `String lieu`, `String commentaire`, `Colis colis` | Statut, instant et colis obligatoires. Lieu et commentaire facultatifs. L'historique dépend du colis et n'existe pas sans lui. |
| `Livreur` | `Long id`, `String nomLiv`, `String prenomLiv`, `String cin`, `String telephone`, `String numeroPermis`, `boolean disponible`, `Set<Tournee> tournees` | CIN unique et obligatoire ; nom, prénom, permis et disponibilité obligatoires. Téléphone facultatif. |
| `Vehicule` | `Long id`, `String immatriculation`, `String marque`, `String modele`, `TypeVehicule typeVehicule`, `double capaciteKg`, `boolean disponible`, `Set<Tournee> tournees` | Immatriculation unique et obligatoire ; type, capacité et disponibilité obligatoires. Capacité strictement positive. Marque et modèle facultatifs. |
| `Tournee` | `Long id`, `LocalDate dateTournee`, `String zone`, `StatutTournee statutTournee`, `Livreur livreur`, `Vehicule vehicule`, `Set<Colis> colis` | Date, zone, statut, livreur et véhicule obligatoires. La tournée peut contenir zéro ou plusieurs colis ; la somme de leurs poids doit rester inférieure ou égale à la capacité du véhicule. |
| `Facture` | `Long id`, `String numeroFacture`, `LocalDate dateEmission`, `BigDecimal montantTotal`, `boolean estPayee`, `Expediteur expediteur`, `Set<Colis> colis` | Numéro unique et obligatoire ; date, montant et état de paiement obligatoires ; un expéditeur obligatoire. La facture contient zéro ou plusieurs colis livrés de cet expéditeur. Le montant est stocké avec deux décimales. |

Les contraintes de positivité et la cohérence du statut sont des règles métier, pas des contraintes de colonne. Les méthodes métier vérifient les opérations prévues ; une validation au niveau service reste nécessaire pour toute autre voie d'écriture.

Les trois énumérations sont regroupées dans le package `tn.fst.spring.livraisoncolis.enums`, séparé du package des entités JPA.

## 3. Énumérations

| Énumération | Valeurs | Justification |
|---|---|---|
| `StatutColis` | `ENREGISTRE`, `PRIS_EN_CHARGE`, `EN_TRANSIT`, `EN_COURS_DE_LIVRAISON`, `LIVRE`, `ECHEC_LIVRAISON`, `RETOURNE` | « le statut suit un enchaînement » donne explicitement une liste fermée et ses transitions. |
| `TypeVehicule` | `CAMIONNETTE`, `CAMION`, `VOITURE`, `MOTO`, `VELO` | « ses véhicules » et le module « Véhicules » demandent une catégorisation finie du type de véhicule ; ces valeurs constituent le jeu initial contrôlé du domaine. |
| `StatutTournee` | `PLANIFIEE`, `EN_COURS`, `TERMINEE`, `ANNULEE` | « organiser les tournées » et le module « Tournées et affectations » justifient un cycle fermé de vie de tournée ; ces valeurs constituent le jeu initial contrôlé. |

`zone` reste un `String` : l'énoncé dit seulement « zone » et ne fournit aucune liste fermée de zones. La transformer en énumération imposerait des valeurs non justifiées et rendrait l'ajout d'une zone inutilement rigide.

## 4. Relations

| Relation | Mots-clés de l'énoncé | Type UML | Multiplicités | Annotation JPA | Côté propriétaire | Côté inverse |
|---|---|---|---|---|---|---|
| `Expediteur` — `Colis` | « colis pour des commerçants », « expéditeur » | Association | `Expediteur 1` — `Colis 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "expediteur")` | `Colis.expediteur`, FK `colis.expediteur_id` | `Expediteur.colis` |
| `Destinataire` — `Colis` | « vers leurs clients », « destinataires » | Association | `Destinataire 1` — `Colis 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "destinataire")` | `Colis.destinataire`, FK `colis.destinataire_id` | `Destinataire.colis` |
| `Tournee` — `Colis` | « une tournée ... + des colis » | Association | `Tournee 0..1` — `Colis 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "tournee")` | `Colis.tournee`, FK nullable `colis.tournee_id` | `Tournee.colis` |
| `Livreur` — `Tournee` | « tournées de ses livreurs » | Association | `Livreur 1` — `Tournee 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "livreur")` | `Tournee.livreur`, FK `tournee.livreur_id` | `Livreur.tournees` |
| `Vehicule` — `Tournee` | « tournées ... de ses véhicules » | Association | `Vehicule 1` — `Tournee 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "vehicule")` | `Tournee.vehicule`, FK `tournee.vehicule_id` | `Vehicule.tournees` |
| `Expediteur` — `Facture` | « facturer ses clients », « facture ... d'un expéditeur » | Association | `Expediteur 1` — `Facture 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "expediteur")` | `Facture.expediteur`, FK `facture.expediteur_id` | `Expediteur.factures` |
| `Facture` — `Colis` | « une facture regroupe des colis livrés » | Association | `Facture 0..1` — `Colis 0..*` | `@ManyToOne` / `@OneToMany(mappedBy = "facture")` | `Colis.facture`, FK nullable `colis.facture_id` | `Facture.colis` |
| `Colis` — `SuiviColis` | « chaque changement de statut crée une ligne d'historique qui n'existe pas sans le colis » | Composition | `Colis 1` ◆— `SuiviColis 0..*` | `@OneToMany(cascade = ALL, orphanRemoval = true)` / `@ManyToOne` | `SuiviColis.colis`, FK `suivi_colis.colis_id` | `Colis.suivis` |

Il n'y a aucun `@ManyToMany`. `Tournee` est une classe centrale qui porte `dateTournee`, `zone`, `statutTournee`, `livreur` et `vehicule`, ainsi que ses colis. Comme `Emprunt` dans l'exercice de bibliothèque, elle représente une affectation datée entre des objets et porte les propriétés propres à cette opération ; ce n'est donc pas une simple table de jointure entre `Livreur` et `Vehicule`. Livreurs et véhicules ne sont jamais reliés directement.

Il n'y a aucun héritage : aucune phrase ne décrit une relation « est-un » entre les classes retenues.

## 5. Pièges de mapping JPA

- Dans une relation bidirectionnelle `@ManyToOne` / `@OneToMany`, le `@ManyToOne` porte la clé étrangère. `mappedBy` doit reprendre exactement son nom Java : `expediteur`, `destinataire`, `tournee`, `facture`, `livreur`, `vehicule` ou `colis`.
- La cascade ne se met pas sur un `@ManyToOne` : supprimer ou persister un colis ne doit pas supprimer son expéditeur, son destinataire, sa tournée ou sa facture, qui ont leur propre cycle de vie et peuvent être partagés.
- Seule la composition `Colis`–`SuiviColis` utilise `cascade = CascadeType.ALL` et `orphanRemoval = true`, car l'énoncé dit qu'une ligne d'historique n'existe pas sans son colis.
- Les associations sont chargées en `FetchType.LAZY`. Les collections sont des `Set` initialisés ; aucun `equals`, `hashCode` ou `toString` généré ne parcourt les associations.
- Les annotations de persistance sont liées à « enregistrer les colis » et aux relations/multiplicités ci-dessus. `@Getter`, `@Setter` et `@NoArgsConstructor` appliquent la convention de code demandée et permettent l'accès aux attributs ainsi que l'instanciation requise par JPA ; elles ne rajoutent pas de concept métier.
- Les huit entités correspondent aux huit tables attendues. Les énumérations ne sont pas des entités et aucune relation ne crée de table de jointure.
