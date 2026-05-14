package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import cat.copernic.EasyTraza.model.AlbaraClient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositori JPA per a la gestió d'albarans de client.
 * Proporciona operacions CRUD sobre l'entitat {@link AlbaraClient}.
 */
@Repository
public interface AlbaraClientRepository extends JpaRepository<AlbaraClient, Long> {

    /**
     * Retorna tots els albarans d'un client concret ordenats per data
     * descendent.
     *
     * @param clientNif NIF del client
     * @return llista d'albarans del client
     */
    List<AlbaraClient> findByClientNifOrderByDataHoraDesc(String clientNif);

    /**
     * Comprova si un client té algun albarà. Usat per bloquejar l'eliminació
     * de clients amb historial.
     *
     * @param clientNif NIF del client
     * @return {@code true} si té almenys un albarà
     */
    boolean existsByClientNif(String clientNif);
}
