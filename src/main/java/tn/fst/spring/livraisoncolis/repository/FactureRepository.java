package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {
}
