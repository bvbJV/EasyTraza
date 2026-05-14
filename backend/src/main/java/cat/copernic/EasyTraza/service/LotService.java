package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.LotDTO;
import cat.copernic.EasyTraza.enums.EstatLot;
import java.util.List;
import cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO;


/**
 * Interfície del servei de gestió de lots.
 * Defineix les operacions de consulta i canvi d'estat (RF10 i RF11).
 */
public interface LotService {

    /**
     * Retorna tots els lots del sistema.
     *
     * @return llista de tots els {@link LotDTO}
     */
    List<LotDTO> findAll();

    /**
     * Retorna els lots filtrats per estat.
     *
     * @param estat l'estat desitjat
     * @return llista de {@link LotDTO} amb l'estat indicat
     */
    List<LotDTO> findByEstat(EstatLot estat);

    /**
     * Retorna els lots filtrats per estat i matèria primera.
     *
     * @param estat            l'estat desitjat
     * @param materiaPrimeraId id de la matèria primera
     * @return llista de {@link LotDTO} que compleixen els dos criteris
     */
    List<LotDTO> findByEstatIMaterial(EstatLot estat, Long materiaPrimeraId);

    /**
     * Cerca un lot per identificador.
     *
     * @param id l'identificador del lot
     * @return el {@link LotDTO} corresponent
     */
    LotDTO findById(Long id);

    /**
     * Inicia un lot (EN_ESTOC → OBERT).
     * Si existeix un lot OBERT amb la mateixa matèria primera, el tanca automàticament (→ ACABAT).
     *
     * @param id l'identificador del lot a iniciar
     * @return el {@link LotDTO} actualitzat
     * @throws jakarta.persistence.EntityNotFoundException si el lot no existeix
     * @throws IllegalStateException si el lot no es troba en estat EN_ESTOC
     */
    LotDTO iniciarLot(Long id);

    /**
     * Finalitza un lot (OBERT → ACABAT).
     *
     * @param id l'identificador del lot a finalitzar
     * @return el {@link LotDTO} actualitzat
     * @throws jakarta.persistence.EntityNotFoundException si el lot no existeix
     * @throws IllegalStateException si el lot no es troba en estat OBERT
     */
    LotDTO finalitzarLot(Long id);
    
    /**
 * Retorna el llistat de traçabilitat per a un lot determinat (RF20).
 * Inclou tots els productes lliurats a clients en albarans associats al lot.
 *
 * @param lotId identificador intern del lot
 * @return llista de {@link LlistatLotLineaDTO} amb la producció del lot
 * @throws jakarta.persistence.EntityNotFoundException si el lot no existeix
 */
List<LlistatLotLiniaDTO> getLlistatPerLot(Long lotId);
}