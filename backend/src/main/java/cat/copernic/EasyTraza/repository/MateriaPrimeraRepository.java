package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.model.MateriaPrimera;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositori JPA per a la gestió de matèries primeres. Proporciona operacions
 * CRUD sobre l'entitat {@link MateriaPrimera}.
 */
@Repository
public interface MateriaPrimeraRepository extends JpaRepository<MateriaPrimera, Long> {

    Optional<MateriaPrimera> findByNom(String nom);

    boolean existsByNom(String nom);

    List<MateriaPrimera> findAllByOrderByNomAsc();

    boolean existsByNomAndIdNot(String nom, Long id);

}
