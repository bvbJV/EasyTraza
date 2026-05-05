package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * Interfície de servei per a la gestió d'albarans de proveïdor.
 * Defineix les operacions CRUD disponibles.
 */
public interface AlbaraProveidorService {

    /**
     * Retorna tots els albarans de proveïdor del sistema.
     * @return llista de {@link AlbaraProveidorDTO}
     */
    List<AlbaraProveidorDTO> findAll();

    /**
     * Cerca un albarà de proveïdor per identificador.
     * @param id l'identificador de l'albarà
     * @return el {@link AlbaraProveidorDTO} corresponent
     */
    AlbaraProveidorDTO findById(Long id);

    /**
     * Crea un nou albarà de proveïdor amb les seves línies.
     * @param dto les dades del nou albarà
     * @param fitxers
     * @return el {@link AlbaraProveidorDTO} de l'albarà creat
     */
    AlbaraProveidorDTO create(AlbaraProveidorDTO dto, List<MultipartFile> fitxers);


    /**
     * Actualitza les dades d'un albarà de proveïdor existent.
     * @param id  l'identificador de l'albarà a actualitzar
     * @param dto les noves dades
     * @param fitxers
     * @return el {@link AlbaraProveidorDTO} actualitzat
     */
    AlbaraProveidorDTO update(Long id, AlbaraProveidorDTO dto, List<MultipartFile> fitxers);


    /**
     * Elimina un albarà de proveïdor per identificador.
     * En eliminar l'albarà, s'eliminen també les seves línies.
     * @param id l'identificador de l'albarà a eliminar
     */
    void delete(Long id);
}