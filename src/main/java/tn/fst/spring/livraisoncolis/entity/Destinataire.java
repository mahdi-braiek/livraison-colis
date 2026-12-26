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

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "destinataire")
@Getter
@Setter
@NoArgsConstructor
public class Destinataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idDestinataire;

    @Column(name = "nom_dest", nullable = false)
    private String nomDest;

    @Column(name = "prenom_dest", nullable = false)
    private String prenomDest;

    private String telephone;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false)
    private String ville;

    @Column(name = "code_postal", nullable = false)
    private String codePostal;

    @OneToMany(mappedBy = "destinataire", fetch = FetchType.LAZY)
    private Set<Colis> colis = new HashSet<>();

    public void ajouterColis(Colis colis) {
        Objects.requireNonNull(colis, "Le colis ne peut pas être null.");
        if (colis.getDestinataire() == this) {
            this.colis.add(colis);
            return;
        }
        if (colis.getDestinataire() != null) {
            colis.getDestinataire().getColis().remove(colis);
        }
        this.colis.add(colis);
        colis.setDestinataire(this);
    }
}
