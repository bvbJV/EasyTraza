package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.model.AlbaraClient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositori JPA per a la gestió d'albarans de client. Proporciona operacions
 * CRUD sobre l'entitat {@link AlbaraClient}.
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
     * Comprova si un client té algun albarà. Usat per bloquejar l'eliminació de
     * clients amb historial.
     *
     * @param clientNif NIF del client
     * @return {@code true} si té almenys un albarà
     */
    boolean existsByClientNif(String clientNif);

    /**
     * Unitats venudes per dia per a tots els productes d'un mes. Retorna
     * [dia(int), totalUnitats(Double)].
     *
     * @param inici
     * @param fi
     * @return
     */
    @Query("""
    SELECT FUNCTION('DAY', ac.dataHora), SUM(lac.quantitat)
    FROM AlbaraClient ac
    JOIN ac.linies lac
    WHERE ac.estat = cat.copernic.EasyTraza.enums.EstatAlbaraClient.LLIURAT
    AND ac.dataHora >= :inici
    AND ac.dataHora <  :fi
    GROUP BY FUNCTION('DAY', ac.dataHora)
    ORDER BY FUNCTION('DAY', ac.dataHora)
    """)
    List<Object[]> findVendesDiariesTotal(@Param("inici") LocalDateTime inici,
            @Param("fi") LocalDateTime fi);

    /**
     * Unitats venudes per dia per a un producte concret d'un mes. Retorna
     * [dia(int), totalUnitats(Double)].
     *
     * @param inici
     * @param fi
     * @param producteId
     * @return
     */
    @Query("""
    SELECT FUNCTION('DAY', ac.dataHora), SUM(lac.quantitat)
    FROM AlbaraClient ac
    JOIN ac.linies lac
    WHERE ac.estat = cat.copernic.EasyTraza.enums.EstatAlbaraClient.LLIURAT
    AND ac.dataHora >= :inici
    AND ac.dataHora <  :fi
    AND lac.producte.id = :producteId
    GROUP BY FUNCTION('DAY', ac.dataHora)
    ORDER BY FUNCTION('DAY', ac.dataHora)
    """)
    List<Object[]> findVendesDiariesPerProducte(@Param("inici") LocalDateTime inici,
            @Param("fi") LocalDateTime fi,
            @Param("producteId") Long producteId);

    /**
     * Comprova si algun albarà conté línies amb un producte concret. Usat per
     * bloquejar l'eliminació de productes referenciats.
     *
     * @param producteId id del producte
     * @return {@code true} si existeix almenys una línia amb aquest producte
     */
    boolean existsByLiniesProducteId(Long producteId);
}
