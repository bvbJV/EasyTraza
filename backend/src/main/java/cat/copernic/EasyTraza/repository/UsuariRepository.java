package cat.copernic.EasyTraza.repository;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.model.Usuari;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

import java.util.Optional;

/**
 * Repositori JPA per a la gestió d'usuaris. Proporciona operacions CRUD sobre
 * l'entitat {@link Usuari}.
 */
@Repository
public interface UsuariRepository extends JpaRepository<Usuari, Long> {

    Optional<Usuari> findByEmail(String email);

    Optional<Usuari> findByNif(String nif);

    boolean existsByNif(String nif);

    boolean existsByNifAndIdNot(String nif, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Usuari> findAllByOrderByNomAsc();
}
