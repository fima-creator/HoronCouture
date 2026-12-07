package ml.horoncouture.repository;

import ml.horoncouture.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    /** Les commandes les plus récentes en premier. */
    List<Commande> findAllByOrderByIdDesc();

    List<Commande> findByClientIdOrderByIdDesc(Long clientId);

    long countByClientId(Long clientId);
}
