package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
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
import tn.fst.spring.livraisoncolis.entity.StatutColis;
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
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional
public class ColisServiceImpl implements IColisService {

    private static final List<StatutColis> STATUTS_FINAUX = List.of(StatutColis.LIVRE, StatutColis.RETOURNE);
    private static final DateTimeFormatter FORMAT_ANNEE = DateTimeFormatter.ofPattern("yyyy");

    private final ColisRepository colisRepository;
    private final SuiviColisRepository suiviColisRepository;
    private final ExpediteurRepository expediteurRepository;
    private final DestinataireRepository destinataireRepository;
    private final ITarifService tarifService;

    @Override
    public ColisResponse creer(ColisRequest request) {
        Expediteur expediteur = trouverExpediteur(request.idExpediteur());
        verifierExpediteur(expediteur);
        Destinataire destinataire = trouverDestinataire(request.idDestinataire());

        Colis colis = new Colis();
        colis.setReferenceColis(genererReferenceUnique());
        colis.setDateCreation(LocalDateTime.now());
        remplirColis(colis, request, expediteur, destinataire);
        colis.setMontant(tarifService.calculerMontant(request.poids(), request.fragile()));
        colis.changerStatut(StatutColis.ENREGISTRE, null, "Colis enregistré");

        return ColisResponse.from(colisRepository.save(colis));
    }

    @Transactional(readOnly = true)
    @Override
    public ColisResponse trouverParId(Long id) {
        Colis colis = trouverColis(id);
        verifierLecture(colis);
        return ColisResponse.from(colis);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ColisResponse> listerTous(Pageable pageable) {
        Authentication auth = utilisateurConnecte();
        if (aRole(auth, "ROLE_ADMIN")) {
            return colisRepository.findAll(pageable).map(ColisResponse::from);
        }
        if (aRole(auth, "ROLE_EXPEDITEUR")) {
            return colisRepository.findByExpediteurEmailIgnoreCase(auth.getName(), pageable).map(ColisResponse::from);
        }
        if (aRole(auth, "ROLE_LIVREUR")) {
            return colisRepository.findByTourneeLivreurCinIgnoreCase(auth.getName(), pageable).map(ColisResponse::from);
        }
        throw new AccessDeniedException("Accès refusé.");
    }

    @Override
    public ColisResponse modifier(Long id, ColisRequest request) {
        Colis colis = trouverColis(id);
        verifierExpediteur(colis.getExpediteur());

        if (colis.getStatut() != StatutColis.ENREGISTRE
                || colis.getTournee() != null
                || colis.getFacture() != null) {
            throw new RegleMetierException(
                    "Seul un colis ENREGISTRE sans tournée ni facture peut être modifié."
            );
        }

        Expediteur expediteur = trouverExpediteur(request.idExpediteur());
        verifierExpediteur(expediteur);
        boolean tarifModifie = Double.compare(colis.getPoids(), request.poids()) != 0
                || colis.isFragile() != request.fragile();
        remplirColis(colis, request, expediteur, trouverDestinataire(request.idDestinataire()));
        if (tarifModifie) {
            colis.setMontant(tarifService.calculerMontant(request.poids(), request.fragile()));
        }

        return ColisResponse.from(colisRepository.save(colis));
    }

    @Override
    public ColisResponse changerStatut(Long id, StatutRequest request) {
        Colis colis = trouverColis(id);
        verifierChangementStatut(colis);

        StatutColis actuel = colis.getStatut();
        StatutColis cible = request.statut();
        if (actuel == cible || !actuel.peutPasserA(cible)) {
            throw new RegleMetierException("Transition de statut interdite : " + actuel + " -> " + cible);
        }

        colis.changerStatut(cible, request.lieu(), request.commentaire());
        return ColisResponse.from(colisRepository.save(colis));
    }

    @Override
    public void supprimer(Long id) {
        Colis colis = trouverColis(id);
        verifierExpediteur(colis.getExpediteur());

        if (colis.getFacture() != null) {
            throw new RegleMetierException("Impossible de supprimer un colis déjà facturé.");
        }
        if (colis.getTournee() != null) {
            throw new RegleMetierException("Impossible de supprimer un colis affecté à une tournée.");
        }
        if (colis.getStatut() != StatutColis.ENREGISTRE) {
            throw new RegleMetierException("Seul un colis ENREGISTRE peut être supprimé.");
        }

        colisRepository.delete(colis);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ColisResponse> rechercher(
            String reference, StatutColis statut, Long idExpediteur, Long idDestinataire,
            Boolean fragile, LocalDate dateDebut, LocalDate dateFin, Pageable pageable
    ) {
        Authentication auth = utilisateurConnecte();
        String expediteurEmail = aRole(auth, "ROLE_EXPEDITEUR") ? auth.getName() : null;
        String livreurCin = aRole(auth, "ROLE_LIVREUR") ? auth.getName() : null;
        if (!aRole(auth, "ROLE_ADMIN") && expediteurEmail == null && livreurCin == null) {
            throw new AccessDeniedException("Accès refusé.");
        }

        String ref = (reference == null || reference.isBlank()) ? null : reference.trim();
        return colisRepository.rechercherAvecPerimetre(
                ref, statut, idExpediteur, idDestinataire, fragile, dateDebut, dateFin,
                expediteurEmail, livreurCin, pageable
        ).map(ColisResponse::from);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ColisResponse> listerNonAffectes() {
        if (!aRole(utilisateurConnecte(), "ROLE_ADMIN")) {
            throw new AccessDeniedException("Accès réservé à l'administrateur.");
        }
        return colisRepository.findByTourneeIsNull().stream().map(ColisResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<ColisResponse> listerEnRetard() {
        Authentication auth = utilisateurConnecte();
        List<Colis> colis;
        if (aRole(auth, "ROLE_ADMIN")) {
            colis = colisRepository.findByDateLivraisonPrevueBeforeAndStatutNotIn(LocalDate.now(), STATUTS_FINAUX);
        } else if (aRole(auth, "ROLE_EXPEDITEUR")) {
            colis = colisRepository.findByDateLivraisonPrevueBeforeAndStatutNotInAndExpediteurEmailIgnoreCase(
                    LocalDate.now(), STATUTS_FINAUX, auth.getName());
        } else {
            throw new AccessDeniedException("Accès refusé.");
        }
        return colis.stream().map(ColisResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<SuiviColisResponse> historiqueParColisId(Long colisId) {
        verifierLecture(trouverColis(colisId));
        return suiviColisRepository.findByColisIdColisOrderByDateEvenementAscIdSuiviAsc(colisId).stream()
                .map(SuiviColisResponse::depuis).toList();
    }

    // Accès public : aucune authentification requise
    @Transactional(readOnly = true)
    @Override
    public List<SuiviColisResponse> historiqueParReference(String reference) {
        if (!colisRepository.existsByReferenceColis(reference)) {
            throw new RessourceIntrouvableException("Colis introuvable : " + reference);
        }
        return suiviColisRepository.findByColisReferenceColisOrderByDateEvenementAscIdSuiviAsc(reference).stream()
                .map(SuiviColisResponse::depuis).toList();
    }

    private void remplirColis(Colis colis, ColisRequest req, Expediteur exp, Destinataire dest) {
        colis.setDescription(req.description());
        colis.setPoids(req.poids());
        colis.setFragile(req.fragile());
        colis.setDateLivraisonPrevue(req.dateLivraisonPrevue());
        colis.setExpediteur(exp);
        colis.setDestinataire(dest);
    }

    private Authentication utilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Utilisateur non authentifié.");
        }
        return auth;
    }

    private boolean aRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }

    private boolean estExpediteur(Authentication auth, Expediteur exp) {
        return exp != null && exp.getEmail() != null && auth.getName().equalsIgnoreCase(exp.getEmail());
    }

    private boolean estLivreur(Authentication auth, Colis colis) {
        return colis.getTournee() != null && colis.getTournee().getLivreur() != null
                && colis.getTournee().getLivreur().getCin() != null
                && auth.getName().equalsIgnoreCase(colis.getTournee().getLivreur().getCin());
    }

    private void verifierExpediteur(Expediteur expediteur) {
        Authentication auth = utilisateurConnecte();
        if (!aRole(auth, "ROLE_ADMIN") && !(aRole(auth, "ROLE_EXPEDITEUR") && estExpediteur(auth, expediteur))) {
            throw new AccessDeniedException("Vous ne pouvez gérer que vos propres colis.");
        }
    }

    private void verifierLecture(Colis colis) {
        Authentication auth = utilisateurConnecte();
        boolean autorise = aRole(auth, "ROLE_ADMIN")
                || (aRole(auth, "ROLE_EXPEDITEUR") && estExpediteur(auth, colis.getExpediteur()))
                || (aRole(auth, "ROLE_LIVREUR") && estLivreur(auth, colis));
        if (!autorise) {
            throw new AccessDeniedException("Accès refusé à ce colis.");
        }
    }

    private void verifierChangementStatut(Colis colis) {
        Authentication auth = utilisateurConnecte();
        if (!aRole(auth, "ROLE_ADMIN") && !(aRole(auth, "ROLE_LIVREUR") && estLivreur(auth, colis))) {
            throw new AccessDeniedException("Vous ne pouvez modifier le statut que des colis de votre tournée.");
        }
    }

    private Colis trouverColis(Long id) {
        return colisRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Colis introuvable : " + id));
    }

    private Expediteur trouverExpediteur(Long id) {
        return expediteurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Expéditeur introuvable : " + id));
    }

    private Destinataire trouverDestinataire(Long id) {
        return destinataireRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Destinataire introuvable : " + id));
    }

    private String genererReferenceUnique() {
        String annee = LocalDate.now().format(FORMAT_ANNEE);
        String ref;
        do {
            ref = "COL-" + annee + "-"
                    + ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        } while (colisRepository.existsByReferenceColis(ref));
        return ref;
    }
}
