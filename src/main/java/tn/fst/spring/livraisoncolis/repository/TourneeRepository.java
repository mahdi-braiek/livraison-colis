package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.entity.Tournee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourneeRepository extends JpaRepository<Tournee, Long> {
}
