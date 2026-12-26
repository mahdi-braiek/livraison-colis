package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.enums.StatutTournee;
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

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "tournee")
@Getter
@Setter
@NoArgsConstructor
public class Tournee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idTournee;

    @Column(name = "date_tournee", nullable = false)
    private LocalDate dateTournee;

    @Column(nullable = false)
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_tournee", nullable = false)
    private StatutTournee statutTournee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livreur_id", nullable = false)
    private Livreur livreur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    @OneToMany(mappedBy = "tournee", fetch = FetchType.LAZY)
    private Set<Colis> colis = new HashSet<>();

    public double chargeTotale() {
        return colis.stream().mapToDouble(Colis::getPoids).sum();
    }

    public double capaciteRestante() {
        if (vehicule == null) {
            throw new IllegalStateException("Un véhicule doit être affecté à la tournée.");
        }
        return vehicule.getCapaciteKg() - chargeTotale();
    }

    public void ajouterColis(Colis colis) {
        Objects.requireNonNull(colis, "Le colis ne peut pas être null.");
        if (colis.getPoids() <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit être positif.");
        }
        if (this.colis.contains(colis)) {
            colis.setTournee(this);
            return;
        }
        if (vehicule != null && chargeTotale() + colis.getPoids() > vehicule.getCapaciteKg()) {
            throw new IllegalArgumentException("La capacité du véhicule serait dépassée.");
        }

        if (colis.getTournee() != null) {
            colis.getTournee().getColis().remove(colis);
        }
        this.colis.add(colis);
        colis.setTournee(this);
    }
}
