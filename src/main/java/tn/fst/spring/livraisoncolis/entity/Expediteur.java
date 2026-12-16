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
import java.util.Set;

@Entity
@Table(name = "expediteur")
@Getter
@Setter
@NoArgsConstructor
public class Expediteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "raison_sociale", nullable = false)
    private String raisonSociale;

    @Column(nullable = false, unique = true)
    private String email;

    private String telephone;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false)
    private String ville;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    @OneToMany(mappedBy = "expediteur", fetch = FetchType.LAZY)
    private Set<Colis> colis = new HashSet<>();

    @OneToMany(mappedBy = "expediteur", fetch = FetchType.LAZY)
    private Set<Facture> factures = new HashSet<>();
}
