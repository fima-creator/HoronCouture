package ml.horoncouture.repository;

import ml.horoncouture.model.Mesure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MesureRepository extends JpaRepository<Mesure, Long> {

    List<Mesure> findByClientId(Long clientId);

    long countByClientId(Long clientId);
}
