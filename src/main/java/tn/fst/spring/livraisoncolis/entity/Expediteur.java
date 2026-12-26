package tn.fst.spring.livraisoncolis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "expediteur")
@Getter
@Setter
@NoArgsConstructor
public class Expediteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_expediteur")
    private Long idExpediteur;

    @Column(name = "raison_sociale", nullable = false)
    private String raisonSociale;

    @Column(nullable = false, unique = true)
    private String email;

    private String telephone;

    private String adresse;

    private String ville;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @OneToMany(mappedBy = "expediteur", fetch = FetchType.LAZY)
    private Set<Colis> colis = new HashSet<>();

    @OneToMany(mappedBy = "expediteur", fetch = FetchType.LAZY)
    private Set<Facture> factures = new HashSet<>();

    public void ajouterColis(Colis colis) {
        Objects.requireNonNull(colis, "Le colis ne peut pas être null.");
        if (colis.getExpediteur() == this) {
            this.colis.add(colis);
            return;
        }
        if (colis.getExpediteur() != null) {
            colis.getExpediteur().getColis().remove(colis);
        }
        this.colis.add(colis);
        colis.setExpediteur(this);
    }

    public void ajouterFacture(Facture facture) {
        Objects.requireNonNull(facture, "La facture ne peut pas être null.");
        if (facture.getExpediteur() == this) {
            factures.add(facture);
            return;
        }
        if (facture.getExpediteur() != null) {
            facture.getExpediteur().getFactures().remove(facture);
        }
        factures.add(facture);
        facture.setExpediteur(this);
    }
}
