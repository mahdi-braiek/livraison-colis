package tn.fst.spring.livraisoncolis.entity;

public enum StatutColis {
    ENREGISTRE,
    PRIS_EN_CHARGE,
    EN_TRANSIT,
    EN_COURS_DE_LIVRAISON,
    LIVRE,
    ECHEC_LIVRAISON,
    RETOURNE;

    public boolean peutPasserA(StatutColis cible) {
        return switch (this) {
            case ENREGISTRE -> cible == PRIS_EN_CHARGE;
            case PRIS_EN_CHARGE -> cible == EN_TRANSIT || cible == EN_COURS_DE_LIVRAISON;
            case EN_TRANSIT -> cible == EN_COURS_DE_LIVRAISON;
            case EN_COURS_DE_LIVRAISON -> cible == LIVRE || cible == ECHEC_LIVRAISON;
            case ECHEC_LIVRAISON -> cible == EN_COURS_DE_LIVRAISON || cible == RETOURNE;
            case LIVRE, RETOURNE -> false;
        };
    }
}
