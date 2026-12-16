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
import java.util.Set;

@Entity
@Table(name = "livreur")
@Getter
@Setter
@NoArgsConstructor
public class Livreur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_liv", nullable = false)
    private String nomLiv;

    @Column(name = "prenom_liv", nullable = false)
    private String prenomLiv;

    @Column(nullable = false, unique = true)
    private String cin;

    private String telephone;

    @Column(name = "numero_permis", nullable = false)
    private String numeroPermis;

    @Column(nullable = false)
    private boolean disponible;

    @OneToMany(mappedBy = "livreur", fetch = FetchType.LAZY)
    private Set<Tournee> tournees = new HashSet<>();
}
