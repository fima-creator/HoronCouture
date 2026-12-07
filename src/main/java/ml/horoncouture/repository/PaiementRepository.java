package ml.horoncouture.repository;

import ml.horoncouture.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    /** Les paiements les plus récents en premier. */
    List<Paiement> findAllByOrderByIdDesc();
}
