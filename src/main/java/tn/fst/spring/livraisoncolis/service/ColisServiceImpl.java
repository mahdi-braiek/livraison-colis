package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.dto.SuiviColisResponse;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Destinataire;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.enums.StatutColis;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.DestinataireRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.SuiviColisRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ColisServiceImpl implements IColisService {

    private static final List<StatutColis> STATUTS_FINAUX = List.of(StatutColis.LIVRE, StatutColis.RETOURNE);
    private static final DateTimeFormatter FORMAT_DATE_REFERENCE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_EXPEDITEUR = "ROLE_EXPEDITEUR";
    private static final String ROLE_LIVREUR = "ROLE_LIVREUR";

    private final ColisRepository colisRepository;
    private final SuiviColisRepository suiviColisRepository;
    private final ExpediteurRepository expediteurRepository;
    private final DestinataireRepository destinataireRepository;
    private final ITarifService tarifService;

    @Override
    public ColisResponse creer(ColisRequest request) {
        Expediteur expediteur = trouverExpediteur(request.expediteurId());
        verifierAccesCreation(expediteur);
        Destinataire destinataire = trouverDestinataire(request.destinataireId());

        Colis colis = new Colis();
        colis.setReferenceColis(genererReferenceUnique());
        colis.setDescription(request.description());
        colis.setPoids(request.poids());
        colis.setFragile(request.fragile());
        colis.setMontant(tarifService.calculerMontant(request.poids(), request.fragile()));
        colis.setDateCreation(LocalDateTime.now());
        colis.setDateLivraisonPrevue(request.dateLivraisonPrevue());
        colis.setExpediteur(expediteur);
        colis.setDestinataire(destinataire);
        colis.changerStatut(StatutColis.ENREGISTRE, null, "Colis enregistré");

        return ColisResponse.depuis(colisRepository.save(colis));
    }

    @Transactional(readOnly = true)
    @Override
    public ColisResponse trouverParId(Long id) {
        Colis colis = trouverEntiteColis(id);
        verifierAccesLecture(colis);
        return ColisResponse.depuis(colis);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ColisResponse> listerTous(Pageable pageable) {
        Authentication auth = exigerAuthentification();
        Page<Colis> page;
        if (aRole(auth, ROLE_ADMIN)) {
            page = colisRepository.findAll(pageable);
        } else if (aRole(auth, ROLE_EXPEDITEUR)) {
            page = colisRepository.findByExpediteurEmailIgnoreCase(auth.getName(), pageable);
        } else if (aRole(auth, ROLE_LIVREUR)) {
            page = colisRepository.findByTourneeLivreurCinIgnoreCase(auth.getName(), pageable);
        } else {
            throw new AccessDeniedException("Accès refusé à la liste des colis.");
        }
        return page.map(ColisResponse::depuis);
    }

    @Override
    public ColisResponse modifier(Long id, ColisRequest request) {
        Colis colis = trouverEntiteColis(id);
        verifierAccesModificationOuSuppression(colis);

        if (STATUTS_FINAUX.contains(colis.getStatut())) {
            throw new RegleMetierException(
                    "Impossible de modifier un colis au statut final : " + colis.getStatut()
            );
        }
        if (colis.getFacture() != null) {
            throw new RegleMetierException("Impossible de modifier un colis déjà facturé.");
        }

        Expediteur expediteur = trouverExpediteur(request.expediteurId());
        verifierAccesCreation(expediteur);
        Destinataire destinataire = trouverDestinataire(request.destinataireId());

        colis.setDescription(request.description());
        colis.setPoids(request.poids());
        colis.setFragile(request.fragile());
        colis.setMontant(tarifService.calculerMontant(request.poids(), request.fragile()));
        colis.setDateLivraisonPrevue(request.dateLivraisonPrevue());
        colis.setExpediteur(expediteur);
        colis.setDestinataire(destinataire);

        return ColisResponse.depuis(colisRepository.save(colis));
    }

    @Override
    public ColisResponse changerStatut(Long id, StatutRequest request) {
        Colis colis = trouverEntiteColis(id);
        verifierAccesChangementStatut(colis);

        StatutColis statutActuel = colis.getStatut();
        StatutColis nouveauStatut = request.statut();

        if (statutActuel == nouveauStatut) {
            throw new RegleMetierException("Le colis est déjà au statut : " + nouveauStatut);
        }
        if (!statutActuel.peutPasserA(nouveauStatut)) {
            throw new RegleMetierException(
                    "Transition de statut interdite : " + statutActuel + " -> " + nouveauStatut
            );
        }

        colis.changerStatut(nouveauStatut, request.lieu(), request.commentaire());
        return ColisResponse.depuis(colisRepository.save(colis));
    }

    @Override
    public void supprimer(Long id) {
        Colis colis = trouverEntiteColis(id);
        verifierAccesModificationOuSuppression(colis);

        if (colis.getFacture() != null) {
            throw new RegleMetierException("Impossible de supprimer un colis déjà facturé.");
        }
        if (colis.getTournee() != null) {
            throw new RegleMetierException("Impossible de supprimer un colis affecté à une tournée.");
        }
        if (colis.getStatut() != StatutColis.ENREGISTRE) {
            throw new RegleMetierException(
                    "Seul un colis au statut ENREGISTRE peut être supprimé (statut actuel : "
                            + colis.getStatut() + ")."
            );
        }

        colisRepository.delete(colis);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ColisResponse> rechercher(
            String reference,
            StatutColis statut,
            Long expediteurId,
            Long destinataireId,
            Boolean fragile,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable
    ) {
        Authentication auth = exigerAuthentification();
        String expediteurEmail = null;
        String livreurCin = null;

        if (aRole(auth, ROLE_ADMIN)) {
            // Aucune restriction supplémentaire
        } else if (aRole(auth, ROLE_EXPEDITEUR)) {
            expediteurEmail = auth.getName();
        } else if (aRole(auth, ROLE_LIVREUR)) {
            livreurCin = auth.getName();
        } else {
            throw new AccessDeniedException("Accès refusé à la recherche de colis.");
        }

        String refNettoyee = (reference == null || reference.isBlank()) ? null : reference.trim();
        return colisRepository.rechercherAvecPerimetre(
                refNettoyee,
                statut,
                expediteurId,
                destinataireId,
                fragile,
                dateDebut,
                dateFin,
                expediteurEmail,
                livreurCin,
                pageable
        ).map(ColisResponse::depuis);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ColisResponse> listerNonAffectes() {
        Authentication auth = exigerAuthentification();
        if (!aRole(auth, ROLE_ADMIN)) {
            throw new AccessDeniedException("Seul un administrateur peut consulter les colis non affectés.");
        }
        return colisRepository.findByTourneeIsNull().stream()
                .map(ColisResponse::depuis)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<ColisResponse> listerEnRetard() {
        Authentication auth = exigerAuthentification();
        List<Colis> colis;
        if (aRole(auth, ROLE_ADMIN)) {
            colis = colisRepository.findByDateLivraisonPrevueBeforeAndStatutNotIn(LocalDate.now(), STATUTS_FINAUX);
        } else if (aRole(auth, ROLE_EXPEDITEUR)) {
            colis = colisRepository.findByDateLivraisonPrevueBeforeAndStatutNotInAndExpediteurEmailIgnoreCase(
                    LocalDate.now(),
                    STATUTS_FINAUX,
                    auth.getName()
            );
        } else {
            throw new AccessDeniedException("Accès refusé aux colis en retard.");
        }
        return colis.stream()
                .map(ColisResponse::depuis)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<SuiviColisResponse> historiqueParColisId(Long colisId) {
        Colis colis = trouverEntiteColis(colisId);
        verifierAccesLecture(colis);
        return suiviColisRepository.findByColisIdColisOrderByDateEvenementAscIdSuiviAsc(colisId).stream()
                .map(SuiviColisResponse::depuis)
                .toList();
    }

    // Accès public : aucune authentification requise
    @Transactional(readOnly = true)
    @Override
    public List<SuiviColisResponse> historiqueParReference(String reference) {
        if (!colisRepository.existsByReferenceColis(reference)) {
            throw new RessourceIntrouvableException("Colis introuvable avec la référence : " + reference);
        }
        return suiviColisRepository.findByColisReferenceColisOrderByDateEvenementAscIdSuiviAsc(reference).stream()
                .map(SuiviColisResponse::depuis)
                .toList();
    }

    private Authentication exigerAuthentification() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Utilisateur non authentifié.");
        }
        return auth;
    }

    private boolean aRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }

    private boolean estProprietaireExpediteur(Authentication auth, Expediteur expediteur) {
        return expediteur != null
                && expediteur.getEmail() != null
                && auth.getName().equalsIgnoreCase(expediteur.getEmail());
    }

    private boolean estLivreurAssigne(Authentication auth, Colis colis) {
        return colis.getTournee() != null
                && colis.getTournee().getLivreur() != null
                && colis.getTournee().getLivreur().getCin() != null
                && auth.getName().equalsIgnoreCase(colis.getTournee().getLivreur().getCin());
    }

    private void verifierAccesCreation(Expediteur expediteur) {
        Authentication auth = exigerAuthentification();
        if (aRole(auth, ROLE_ADMIN)) {
            return;
        }
        if (aRole(auth, ROLE_EXPEDITEUR) && estProprietaireExpediteur(auth, expediteur)) {
            return;
        }
        throw new AccessDeniedException("Vous ne pouvez gérer que vos propres colis.");
    }

    private void verifierAccesModificationOuSuppression(Colis colis) {
        Authentication auth = exigerAuthentification();
        if (aRole(auth, ROLE_ADMIN)) {
            return;
        }
        if (aRole(auth, ROLE_EXPEDITEUR) && estProprietaireExpediteur(auth, colis.getExpediteur())) {
            return;
        }
        throw new AccessDeniedException("Vous ne pouvez modifier ou supprimer que vos propres colis.");
    }

    private void verifierAccesLecture(Colis colis) {
        Authentication auth = exigerAuthentification();
        if (aRole(auth, ROLE_ADMIN)) {
            return;
        }
        if (aRole(auth, ROLE_EXPEDITEUR) && estProprietaireExpediteur(auth, colis.getExpediteur())) {
            return;
        }
        if (aRole(auth, ROLE_LIVREUR) && estLivreurAssigne(auth, colis)) {
            return;
        }
        throw new AccessDeniedException("Accès refusé à ce colis.");
    }

    private void verifierAccesChangementStatut(Colis colis) {
        Authentication auth = exigerAuthentification();
        if (aRole(auth, ROLE_ADMIN)) {
            return;
        }
        if (aRole(auth, ROLE_LIVREUR) && estLivreurAssigne(auth, colis)) {
            return;
        }
        throw new AccessDeniedException("Vous ne pouvez modifier le statut que des colis de votre tournée.");
    }

    private Colis trouverEntiteColis(Long id) {
        return colisRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Colis introuvable avec l'id : " + id));
    }

    private Expediteur trouverExpediteur(Long id) {
        return expediteurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Expéditeur introuvable avec l'id : " + id));
    }

    private Destinataire trouverDestinataire(Long id) {
        return destinataireRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Destinataire introuvable avec l'id : " + id));
    }

    private String genererReferenceUnique() {
        String date = LocalDate.now().format(FORMAT_DATE_REFERENCE);
        String reference;
        do {
            String suffixe = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            reference = "COL-" + date + "-" + suffixe;
        } while (colisRepository.existsByReferenceColis(reference));
        return reference;
    }
}
