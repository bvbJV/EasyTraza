package cat.copernic.EasyTraza.repository;

/**
 * @author [bharr]
 */
import cat.copernic.EasyTraza.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositori JPA per a la gestió de clients.
 * Proporciona operacions CRUD sobre l'entitat {@link Client}.
 * La clau primària és el NIF (String).
 */
@Repository
public interface ClientRepository extends JpaRepository<Client, String> {

    boolean existsByNif(String nif);

    List<Client> findAllByOrderByNomAscCognomsAsc();
}