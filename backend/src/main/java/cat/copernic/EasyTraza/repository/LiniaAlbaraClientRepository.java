package cat.copernic.EasyTraza.repository;

import cat.copernic.EasyTraza.model.LiniaAlbaraClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author bharr
 */
@Repository
public interface LiniaAlbaraClientRepository extends JpaRepository<LiniaAlbaraClient, Long> {

    /**
     * Comprova si algun operari té línies de producció creades. Usat per
     * bloquejar l'eliminació d'usuaris amb historial de producció.
     *
     * @param operariId id de l'usuari/operari
     * @return {@code true} si existeix almenys una línia associada
     */
    boolean existsByOperariId(Long operariId);

}
