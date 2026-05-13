package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.LiniaAlbaraProveidor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositori JPA per a les línies d'albarà de proveïdor. Proporciona les
 * consultes necessàries per verificar l'estat dels lots associats a un albarà
 * sense dependre del FK directe Lot → AlbaraProveidor.
 */
@Repository
public interface LiniaAlbaraProveidorRepository extends JpaRepository<LiniaAlbaraProveidor, Long> {

    /**
     * Comprova si un albarà té alguna línia el lot de la qual es troba en
     * algun dels estats indicats. Usat per impedir la modificació o
     * eliminació d'albarans amb lots ja iniciats o finalitzats.
     *
     * @param albaraId id de l'albarà
     * @param estats   llista d'estats a comprovar (p. ex. OBERT, ACABAT)
     * @return {@code true} si existeix almenys una línia en aquells estats
     */
    boolean existsByAlbaraProveidorIdAndLotEstatIn(Long albaraId, List<EstatLot> estats);

    /**
     * Retorna totes les línies d'un albarà concret.
     *
     * @param albaraId id de l'albarà
     * @return llista de línies de l'albarà
     */
    List<LiniaAlbaraProveidor> findByAlbaraProveidorId(Long albaraId);

    /**
     * Comprova si un lot és referenciat per algun albarà diferent de l'indicat.
     * Usat a l'eliminació per saber si el lot es pot esborrar de forma segura.
     *
     * @param lotId    id del lot
     * @param albaraId id de l'albarà que s'està eliminant (exclòs de la cerca)
     * @return {@code true} si el lot pertany també a un altre albarà
     */
    boolean existsByLotIdAndAlbaraProveidorIdNot(Long lotId, Long albaraId);
    
    void deleteByAlbaraProveidorId(Long albaraProveidorId);
}
