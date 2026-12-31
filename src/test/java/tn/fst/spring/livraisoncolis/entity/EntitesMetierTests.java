package tn.fst.spring.livraisoncolis.entity;

import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.LivreurRepository;
import tn.fst.spring.livraisoncolis.repository.TourneeRepository;
import tn.fst.spring.livraisoncolis.repository.VehiculeRepository;
import tn.fst.spring.livraisoncolis.service.TourneeServiceImpl;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntitesMetierTests {

    private static final List<Class<?>> ENTITES = List.of(
            Colis.class,
            Destinataire.class,
            Expediteur.class,
            Facture.class,
            Livreur.class,
            SuiviColis.class,
            Tournee.class,
            Vehicule.class
    );

    @Test
    void mappingJpaDeclareLesHuitTablesSansTableDeJointure() {
        Set<String> tables = ENTITES.stream()
                .filter(type -> type.isAnnotationPresent(Entity.class))
                .map(type -> type.getAnnotation(Table.class).name())
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(Set.of(
                "colis",
                "destinataire",
                "expediteur",
                "facture",
                "livreur",
                "suivi_colis",
                "tournee",
                "vehicule"
        ), tables);

        assertTrue(ENTITES.stream()
                .flatMap(type -> List.of(type.getDeclaredFields()).stream())
                .noneMatch(field -> field.isAnnotationPresent(ManyToMany.class)
                        || field.isAnnotationPresent(JoinTable.class)));
    }

    @Test
    void chaqueOneToManyReferenceUnManyToOneProprietaire() throws ReflectiveOperationException {
        for (Class<?> entite : ENTITES) {
            for (Field collection : entite.getDeclaredFields()) {
                OneToMany relation = collection.getAnnotation(OneToMany.class);
                if (relation == null) {
                    continue;
                }

                Type collectionType = collection.getGenericType();
                assertTrue(collectionType instanceof ParameterizedType);
                Type[] arguments = ((ParameterizedType) collectionType).getActualTypeArguments();
                assertTrue(arguments[0] instanceof Class<?>);

                Class<?> cible = (Class<?>) arguments[0];
                Field proprietaire = cible.getDeclaredField(relation.mappedBy());
                assertTrue(proprietaire.isAnnotationPresent(ManyToOne.class));
                assertEquals(entite, proprietaire.getType());
            }
        }
    }

    @Test
    void statutColisSuitLesTransitionsAutorisees() {
        assertTrue(StatutColis.ENREGISTRE.peutPasserA(StatutColis.PRIS_EN_CHARGE));
        assertTrue(StatutColis.PRIS_EN_CHARGE.peutPasserA(StatutColis.EN_COURS_DE_LIVRAISON));
        assertFalse(StatutColis.ENREGISTRE.peutPasserA(StatutColis.LIVRE));
        assertFalse(StatutColis.LIVRE.peutPasserA(StatutColis.RETOURNE));
    }

    @Test
    void changementDeStatutAjouteUnSuiviEtRefuseLesTransitionsInvalides() {
        Colis colis = new Colis();
        colis.setStatut(StatutColis.ENREGISTRE);
        colis.setStatut(StatutColis.PRIS_EN_CHARGE);

        assertEquals(2, colis.getSuivis().size());
        assertTrue(colis.getSuivis().stream()
                .allMatch(suivi -> suivi.getColis() == colis));
        assertThrows(RegleMetierException.class, () -> colis.setStatut(StatutColis.LIVRE));
    }

    @Test
    void estEnRetardDependDeLaDateEtDuStatutFinal() {
        Colis colis = new Colis();
        colis.setDateLivraisonPrevue(LocalDate.now().minusDays(1));
        colis.setStatut(StatutColis.ENREGISTRE);
        assertTrue(colis.estEnRetard());

        colis.setStatut(StatutColis.PRIS_EN_CHARGE);
        colis.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
        colis.setStatut(StatutColis.LIVRE);
        assertFalse(colis.estEnRetard());
    }

    @Test
    void tourneeCalculeLaChargeEtRefuseDeDepasserLaCapacite() {
        Vehicule vehicule = new Vehicule();
        vehicule.setCapaciteKg(10);

        Tournee tournee = new Tournee();
        tournee.setVehicule(vehicule);
        tournee.setStatutTournee(StatutTournee.PLANIFIEE);

        Colis colis1 = new Colis();
        colis1.setPoids(6);
        Colis colis2 = new Colis();
        colis2.setPoids(4);
        Colis colisTropLourd = new Colis();
        colisTropLourd.setPoids(1);

        tournee.ajouterColis(colis1);
        tournee.ajouterColis(colis2);
        colisTropLourd.setStatut(StatutColis.ENREGISTRE);

        assertEquals(10, tournee.chargeTotale());
        assertEquals(0, tournee.capaciteRestante());

        TourneeRepository tourneeRepository = mock(TourneeRepository.class);
        ColisRepository colisRepository = mock(ColisRepository.class);
        when(tourneeRepository.findById(1L)).thenReturn(Optional.of(tournee));
        when(colisRepository.findById(3L)).thenReturn(Optional.of(colisTropLourd));
        TourneeServiceImpl service = new TourneeServiceImpl(
                tourneeRepository,
                mock(LivreurRepository.class),
                mock(VehiculeRepository.class),
                colisRepository
        );

        assertThrows(RegleMetierException.class, () -> service.affecterColis(1L, 3L));
    }

    @Test
    void factureAccepteSeulementLesColisLivresDeSonExpediteur() {
        Expediteur expediteur = new Expediteur();
        Facture facture = new Facture();
        facture.setExpediteur(expediteur);

        Colis colis = new Colis();
        colis.setExpediteur(expediteur);
        colis.setStatut(StatutColis.ENREGISTRE);
        assertThrows(RegleMetierException.class, () -> facture.ajouterColis(colis));

        colis.setStatut(StatutColis.PRIS_EN_CHARGE);
        colis.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
        colis.setStatut(StatutColis.LIVRE);
        facture.ajouterColis(colis);

        assertTrue(facture.getColis().contains(colis));
        assertEquals(facture, colis.getFacture());
    }
}
