package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "facture")
@Getter
@Setter
@NoArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture")
    private Long idFacture;

    @Column(name = "numero_facture", nullable = false, unique = true)
    private String numeroFacture;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal;

    @Column(name = "est_payee", nullable = false)
    private Boolean estPayee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Expediteur expediteur;

    @OneToMany(mappedBy = "facture", fetch = FetchType.LAZY)
    private Set<Colis> colis = new HashSet<>();

    public void ajouterColis(Colis colis) {
        Objects.requireNonNull(colis, "Le colis ne peut pas être null.");
        if (colis.getStatut() != StatutColis.LIVRE) {
            throw new RegleMetierException("Une facture ne peut regrouper que des colis livrés.");
        }
        if (!memeExpediteur(colis.getExpediteur())) {
            throw new RegleMetierException("Le colis doit appartenir à l'expéditeur de la facture.");
        }

        if (this.colis.contains(colis)) {
            colis.setFacture(this);
            return;
        }
        if (colis.getFacture() != null) {
            colis.getFacture().getColis().remove(colis);
        }
        this.colis.add(colis);
        colis.setFacture(this);
    }

    private boolean memeExpediteur(Expediteur autre) {
        if (expediteur == null || autre == null) {
            return false;
        }
        if (expediteur == autre) {
            return true;
        }
        Long idExpediteur = expediteur.getIdExpediteur();
        return idExpediteur != null && idExpediteur.equals(autre.getIdExpediteur());
    }
}
