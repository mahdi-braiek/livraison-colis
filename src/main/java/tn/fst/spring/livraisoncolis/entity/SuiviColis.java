package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.enums.StatutColis;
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
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "suivi_colis")
@Getter
@Setter
@NoArgsConstructor
public class SuiviColis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idSuivi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutColis statut;

    @Column(name = "date_evenement", nullable = false)
    private LocalDateTime dateEvenement;

    private String lieu;

    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "colis_id", nullable = false)
    private Colis colis;

    public static SuiviColis de(
            Colis colis,
            StatutColis statut,
            LocalDateTime dateEvenement,
            String lieu,
            String commentaire
    ) {
        Objects.requireNonNull(colis, "Le colis du suivi est obligatoire.");
        Objects.requireNonNull(statut, "Le statut du suivi est obligatoire.");
        Objects.requireNonNull(dateEvenement, "La date de l'événement est obligatoire.");

        SuiviColis suivi = new SuiviColis();
        suivi.setStatut(statut);
        suivi.setDateEvenement(dateEvenement);
        suivi.setLieu(lieu);
        suivi.setCommentaire(commentaire);
        colis.ajouterSuivi(suivi);
        return suivi;
    }
}
