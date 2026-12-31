package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "colis")
@Getter
@Setter
@NoArgsConstructor
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idColis;

    @Column(name = "reference_colis", nullable = false, unique = true, length = 30)
    private String referenceColis;

    private String description;

    @Column(nullable = false)
    private double poids;

    @Column(nullable = false)
    private boolean fragile;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_livraison_prevue", nullable = false)
    private LocalDate dateLivraisonPrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutColis statut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Expediteur expediteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Destinataire destinataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournee_id")
    private Tournee tournee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    @OneToMany(mappedBy = "colis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<SuiviColis> suivis = new HashSet<>();

    public boolean estEnRetard() {
        return dateLivraisonPrevue != null
                && dateLivraisonPrevue.isBefore(LocalDate.now())
                && statut != null
                && statut != StatutColis.LIVRE
                && statut != StatutColis.RETOURNE;
    }

    public void setStatut(StatutColis nouveauStatut) {
        changerStatut(nouveauStatut, null, null);
    }

    public void changerStatut(StatutColis nouveauStatut, String lieu, String commentaire) {
        Objects.requireNonNull(nouveauStatut, "Le statut du colis est obligatoire.");

        if (statut == null) {
            if (nouveauStatut != StatutColis.ENREGISTRE) {
                throw new RegleMetierException("Le statut initial d'un colis doit être ENREGISTRE.");
            }
        } else if (statut != nouveauStatut && !statut.peutPasserA(nouveauStatut)) {
            throw new RegleMetierException("Transition de statut interdite : " + statut + " -> " + nouveauStatut);
        } else if (statut == nouveauStatut) {
            return;
        }

        statut = nouveauStatut;
        SuiviColis.de(this, nouveauStatut, LocalDateTime.now(), lieu, commentaire);
    }

    public void retirerDeTournee() {
        if (tournee != null) {
            tournee.getColis().remove(this);
            tournee = null;
        }
        statut = StatutColis.ENREGISTRE;
        SuiviColis.de(this, statut, LocalDateTime.now(), null, "Retiré de la tournée");
    }

    public void ajouterSuivi(SuiviColis suivi) {
        Objects.requireNonNull(suivi, "Le suivi ne peut pas être null.");

        if (suivi.getColis() == this) {
            suivis.add(suivi);
            return;
        }
        if (suivi.getColis() != null) {
            suivi.getColis().getSuivis().remove(suivi);
        }

        suivis.add(suivi);
        suivi.setColis(this);
    }
}
