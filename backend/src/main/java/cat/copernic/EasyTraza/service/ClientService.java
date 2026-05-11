package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ClientDTO;

import java.util.List;

/**
 * Interfície de servei per a la gestió de clients.
 * Defineix les operacions CRUD disponibles.
 */
public interface ClientService {

    List<ClientDTO> findAll();

    ClientDTO findByNif(String nif);

    ClientDTO create(ClientDTO dto);

    ClientDTO update(String nif, ClientDTO dto);

    void delete(String nif);
}