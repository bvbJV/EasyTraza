package cat.copernic.EasyTraza.repository;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.Lot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositori JPA per a l'entitat {@link Lot}. La relació amb AlbaraProveidor
 * s'ha mogut a LiniaAlbaraProveidor; les consultes per albarà es fan via
 * {@link LiniaAlbaraProveidorRepository}.
 */
public interface LotRepository extends JpaRepository<Lot, Long> {

    /**
     * Comprova si existeix algun lot associat a una matèria primera concreta.
     * Usat per bloquejar l'eliminació de matèries primeres amb lots vinculats.
     *
     * @param materiaPrimeraId id de la matèria primera
     * @return {@code true} si existeix almenys un lot associat
     */
    boolean existsByMateriaPrimeraId(Long materiaPrimeraId);

    /**
     * Retorna tots els lots amb un estat determinat.
     *
     * @param estat l'estat pel qual filtrar
     * @return llista de lots amb l'estat indicat
     */
    List<Lot> findByEstat(EstatLot estat);

    /**
     * Retorna tots els lots d'una matèria primera i estat concrets.
     *
     * @param materiaPrimeraId id de la matèria primera
     * @param estat            estat pel qual filtrar
     * @return llista de lots que compleixen els dos criteris
     */
    List<Lot> findByMateriaPrimeraIdAndEstat(Long materiaPrimeraId, EstatLot estat);

    /**
     * Retorna el primer lot OBERT per a una matèria primera donada. Usat per
     * detectar conflictes abans d'iniciar un nou lot.
     *
     * @param materiaPrimeraId id de la matèria primera
     * @param estat            ha de ser {@link EstatLot#OBERT}
     * @return un Optional amb el lot conflictiu, o buit si no n'hi ha
     */
    Optional<Lot> findFirstByMateriaPrimeraIdAndEstat(Long materiaPrimeraId, EstatLot estat);

    /**
     * Cerca un lot per la seva clau de negoci: identificador de lot,
     * CIF del proveïdor i id de la matèria primera. Permet el patró
     * "find-or-create" a la recepció d'albarans.
     *
     * @param idLot            codi del lot de l'embalatge
     * @param proveidorCif     CIF del proveïdor
     * @param materiaPrimeraId id de la matèria primera
     * @return el lot existent, o buit si no existeix
     */
    Optional<Lot> findByIdLotAndProveidorCifAndMateriaPrimeraId(
            String idLot, String proveidorCif, Long materiaPrimeraId);

    /**
     * Retorna el llistat de producció associat a un lot concret (RF20).
     * Recorre la relació ManyToMany albara_client_lots per obtenir totes les
     * línies de client dels albarans lliurats que van tenir aquell lot obert.
     *
     * @param lotId identificador intern del lot
     * @return llista de línies de traçabilitat
     */
    @Query("""
        SELECT new cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO(
            lac.producte.nom,
            lac.quantitat,
            CONCAT(ac.client.nom, ' ', ac.client.cognoms),
            ac.id,
            ac.dataHora
        )
        FROM AlbaraClient ac
        JOIN ac.linies lac
        JOIN ac.lots lot
        WHERE lot.id = :lotId
        AND ac.estat = cat.copernic.EasyTraza.enums.EstatAlbaraClient.LLIURAT
        ORDER BY ac.dataHora ASC
        """)
    List<LlistatLotLiniaDTO> findLlistatPerLot(@Param("lotId") Long lotId);
    
    /**
 * Retorna tots els lots amb un estat i data d'acabament concrets.
 * Usat per incloure lots tancats el mateix dia del lliurament (RF20).
 *
 * @param estat           l'estat del lot (ACABAT)
 * @param dataAcabament   la data de tancament a filtrar
 * @return llista de lots que compleixen els dos criteris
 */
List<Lot> findByEstatAndDataAcabament(EstatLot estat, LocalDate dataAcabament);
}