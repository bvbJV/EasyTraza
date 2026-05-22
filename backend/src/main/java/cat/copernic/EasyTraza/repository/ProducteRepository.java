package cat.copernic.EasyTraza.repository;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.model.Producte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * Repositori JPA per a la gestió de productes. Proporciona operacions CRUD
 * sobre l'entitat {@link Producte}.
 */
@Repository
public interface ProducteRepository extends JpaRepository<Producte, Long> {

    boolean existsByNom(String nom);

    boolean existsByDescripcio(String descripcio);

    List<Producte> findAllByOrderByNomAsc();

    boolean existsByNomAndIdNot(String nom, Long id);

}
