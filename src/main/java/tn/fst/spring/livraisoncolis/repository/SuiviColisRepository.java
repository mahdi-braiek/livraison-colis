package tn.fst.spring.livraisoncolis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.spring.livraisoncolis.entity.SuiviColis;

import java.util.List;

public interface SuiviColisRepository extends JpaRepository<SuiviColis, Long> {

    List<SuiviColis> findByColisIdColisOrderByDateEvenementAscIdSuiviAsc(Long colisId);

    List<SuiviColis> findByColisReferenceColisOrderByDateEvenementAscIdSuiviAsc(String referenceColis);
}
