
package ml.horoncouture.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ml.horoncouture.model.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

}
