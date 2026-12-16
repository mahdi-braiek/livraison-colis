# Diagramme de classes

Le diagramme reprend les classes justifiées dans l'analyse de l'énoncé. Les multiplicités sont indiquées à chaque extrémité ; les relations sont bidirectionnelles et représentées sans flèche de navigation. La composition exprime la dépendance de l'historique au colis.

```mermaid
classDiagram
    class Expediteur {
        Long id
        String raisonSociale
        String email
        String telephone
        String adresse
        String ville
        LocalDate dateInscription
    }

    class Destinataire {
        Long id
        String nomDest
        String prenomDest
        String telephone
        String adresse
        String ville
        String codePostal
    }

    class Colis {
        Long id
        String referenceColis
        String description
        double poids
        boolean fragile
        BigDecimal montant
        LocalDateTime dateCreation
        LocalDate dateLivraisonPrevue
        StatutColis statut
        boolean estEnRetard()
        void setStatut(StatutColis statut)
        void ajouterSuivi(SuiviColis suivi)
    }

    class SuiviColis {
        Long id
        StatutColis statut
        LocalDateTime dateEvenement
        String lieu
        String commentaire
        SuiviColis de(Colis colis, StatutColis statut, LocalDateTime dateEvenement, String lieu, String commentaire)$
    }

    class Livreur {
        Long id
        String nomLiv
        String prenomLiv
        String cin
        String telephone
        String numeroPermis
        boolean disponible
    }

    class Vehicule {
        Long id
        String immatriculation
        String marque
        String modele
        TypeVehicule typeVehicule
        double capaciteKg
        boolean disponible
    }

    class Tournee {
        Long id
        LocalDate dateTournee
        String zone
        StatutTournee statutTournee
        double chargeTotale()
        double capaciteRestante()
        void ajouterColis(Colis colis)
    }

    class Facture {
        Long id
        String numeroFacture
        LocalDate dateEmission
        BigDecimal montantTotal
        boolean estPayee
        void ajouterColis(Colis colis)
    }

    class StatutColis {
        <<enumeration>>
        ENREGISTRE
        PRIS_EN_CHARGE
        EN_TRANSIT
        EN_COURS_DE_LIVRAISON
        LIVRE
        ECHEC_LIVRAISON
        RETOURNE
        peutPasserA(StatutColis cible) boolean
    }

    class TypeVehicule {
        <<enumeration>>
        CAMIONNETTE
        CAMION
        VOITURE
        MOTO
        VELO
    }

    class StatutTournee {
        <<enumeration>>
        PLANIFIEE
        EN_COURS
        TERMINEE
        ANNULEE
    }

    Expediteur "1" -- "0..*" Colis
    Destinataire "1" -- "0..*" Colis
    Tournee "0..1" -- "0..*" Colis
    Livreur "1" -- "0..*" Tournee
    Vehicule "1" -- "0..*" Tournee
    Expediteur "1" -- "0..*" Facture
    Facture "0..1" -- "0..*" Colis
    Colis "1" *-- "0..*" SuiviColis
```

Le code source maintient les deux côtés des associations par les méthodes `ajouterSuivi`, `ajouterColis` de `Tournee` et `ajouterColis` de `Facture`. La méthode `Colis.setStatut` crée l'entrée d'historique à chaque transition valide.

Les énumérations sont définies dans `tn.fst.spring.livraisoncolis.enums`, séparées des entités JPA.
