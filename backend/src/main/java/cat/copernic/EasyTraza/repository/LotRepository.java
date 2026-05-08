package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.Lot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositori JPA per a l'entitat {@link Lot}. Proporciona consultes derivades
 * per filtrar per estat i matèria primera.
 */
public interface LotRepository extends JpaRepository<Lot, Long> {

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
     * @param estat estat pel qual filtrar
     * @return llista de lots que compleixen els dos criteris
     */
    List<Lot> findByMateriaPrimeraIdAndEstat(Long materiaPrimeraId, EstatLot estat);

    /**
     * Retorna el primer lot OBERT per a una matèria primera donada. Usat per
     * detectar conflictes abans d'iniciar un nou lot.
     *
     * @param materiaPrimeraId id de la matèria primera
     * @param estat ha de ser {@link EstatLot#OBERT}
     * @return un Optional amb el lot conflictiu, o buit si no n'hi ha
     */
    Optional<Lot> findFirstByMateriaPrimeraIdAndEstat(Long materiaPrimeraId, EstatLot estat);

    /**
     * Retorna tots els lots associats a un albarà de proveïdor.
     *
     * @param albaraProveidorId
     * @return
     */
    List<Lot> findByAlbaraProveidorId(Long albaraProveidorId);

    /**
     * Comprova si un albarà té algun lot en algun dels estats indicats.
     *
     * @param albaraProveidorId
     * @param estats
     * @return
     */
    boolean existsByAlbaraProveidorIdAndEstatIn(Long albaraProveidorId, List<EstatLot> estats);
}
