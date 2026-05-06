package cat.copernic.EasyTraza.repository;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.model.Proveidor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositori JPA per a la gestió de proveïdors.
 * Proporciona operacions CRUD sobre l'entitat {@link Proveidor}.
 */
@Repository
public interface ProveidorRepository extends JpaRepository<Proveidor, Long> {

    Optional<Proveidor> findByCif(String cif);

    boolean existsByCif(String cif);

    boolean existsByCifAndIdNot(String cif, Long id);
    
    List<Proveidor> findAllByOrderByNomAsc();
}