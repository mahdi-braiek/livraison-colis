package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.enums.TypeVehicule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "vehicule")
@Getter
@Setter
@NoArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idVehicule;

    @Column(nullable = false, unique = true)
    private String immatriculation;

    private String marque;

    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_vehicule", nullable = false)
    private TypeVehicule typeVehicule;

    @Column(name = "capacite_kg", nullable = false)
    private double capaciteKg;

    @Column(nullable = false)
    private boolean disponible;

    @OneToMany(mappedBy = "vehicule", fetch = FetchType.LAZY)
    private Set<Tournee> tournees = new HashSet<>();

    public void ajouterTournee(Tournee tournee) {
        Objects.requireNonNull(tournee, "La tournée ne peut pas être null.");
        if (tournee.getVehicule() == this) {
            tournees.add(tournee);
            return;
        }
        if (tournee.getVehicule() != null) {
            tournee.getVehicule().getTournees().remove(tournee);
        }
        tournees.add(tournee);
        tournee.setVehicule(this);
    }
}
