package tn.fst.spring.livraisoncolis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import tn.fst.spring.livraisoncolis.entity.Destinataire;

public interface DestinataireRepository extends JpaRepository<Destinataire, Long> {

    List<Destinataire> findByNomDestContainingIgnoreCase(String nom);

    List<Destinataire> findByVille(String ville);
}
