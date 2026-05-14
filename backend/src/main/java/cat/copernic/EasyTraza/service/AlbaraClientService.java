package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.AlbaraClientDTO;
import cat.copernic.EasyTraza.dto.GraficRespostaDTO;
import java.util.List;

/**
 * Interfície de servei per a la gestió d'albarans de client. Defineix les
 * operacions CRUD i l'operació de lliurament.
 */
public interface AlbaraClientService {

    /**
     * Retorna tots els albarans de client del sistema.
     *
     * @return llista de {@link AlbaraClientDTO}
     */
    List<AlbaraClientDTO> findAll();

    /**
     * Cerca un albarà de client per identificador.
     *
     * @param id l'identificador de l'albarà
     * @return el {@link AlbaraClientDTO} corresponent
     * @throws jakarta.persistence.EntityNotFoundException si no existeix
     */
    AlbaraClientDTO findById(Long id);

    /**
     * Crea un nou albarà de client en estat PENDENT.
     *
     * @param dto les dades del nou albarà
     * @return el {@link AlbaraClientDTO} de l'albarà creat
     * @throws jakarta.persistence.EntityNotFoundException si el client, algun
     * producte o algun operari no existeix
     */
    AlbaraClientDTO create(AlbaraClientDTO dto);

    /**
     * Actualitza les dades d'un albarà de client en estat PENDENT.
     *
     * @param id l'identificador de l'albarà a actualitzar
     * @param dto les noves dades
     * @return el {@link AlbaraClientDTO} actualitzat
     * @throws IllegalStateException si l'albarà ja és LLIURAT
     * @throws jakarta.persistence.EntityNotFoundException si l'albarà, el
     * client, algun producte o algun operari no existeix
     */
    AlbaraClientDTO update(Long id, AlbaraClientDTO dto);

    /**
     * Elimina un albarà de client. Només es poden eliminar albarans PENDENT.
     *
     * @param id l'identificador de l'albarà a eliminar
     * @throws IllegalStateException si l'albarà ja és LLIURAT
     * @throws jakarta.persistence.EntityNotFoundException si no existeix
     */
    void delete(Long id);

    /**
     * Marca un albarà de client com a LLIURAT (PENDENT → LLIURAT). Un cop
     * lliurat, l'albarà no pot ser modificat ni eliminat. Tots els productes de
     * l'albarà queden associats temporalment als lots en estat OBERT en el
     * moment del lliurament (traçabilitat per dates).
     *
     * @param id l'identificador de l'albarà a lliurar
     * @return el {@link AlbaraClientDTO} actualitzat
     * @throws IllegalStateException si l'albarà ja és LLIURAT
     * @throws jakarta.persistence.EntityNotFoundException si no existeix
     */
    AlbaraClientDTO lliurar(Long id);

    /**
     * Retorna les dades per al gràfic mensual (RF23).
     *
     * @param any any consultat
     * @param mes mes (1–12) consultat
     * @param producteId id del producte, o {@code null} per a tots
     * @param etiqueta nom de la sèrie per al gràfic
     * @return
     */
    GraficRespostaDTO getGraficMensual(int any, int mes, Long producteId, String etiqueta);
}
