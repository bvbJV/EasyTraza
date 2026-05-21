package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.UsuariDTO;
import java.util.List;

/**
 * Interfície de servei per a la gestió d'usuaris. Defineix les operacions CRUD
 * disponibles.
 */
public interface UsuariService {

    List<UsuariDTO> findAll();

    UsuariDTO findById(Long id);

    UsuariDTO create(UsuariDTO dto);

    UsuariDTO update(Long id, UsuariDTO dto);

    void delete(Long id);

    /**
     * Activa o desactiva la capacitat d'autenticació d'un usuari (RF29). Quan
     * es desactiva, l'usuari només pot identificar-se sense contrasenya.
     *
     * @param id l'identificador de l'usuari
     * @param activa true per activar l'autenticació, false per desactivar-la
     */
    void toggleAutenticacio(Long id, boolean activa);

    /**
     * Actualitza el perfil de l'usuari autenticat (RF27). No permet canviar el
     * rol ni l'autenticació activa.
     *
     * @param id l'identificador de l'usuari
     * @param dto les noves dades del perfil
     * @return el DTO actualitzat
     */
    UsuariDTO editarPerfil(Long id, UsuariDTO dto);
}
