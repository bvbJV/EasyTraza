package cat.copernic.EasyTraza.service;

/**
 * @author [bharr]
 */
import cat.copernic.EasyTraza.dto.ClientDTO;
import cat.copernic.EasyTraza.model.Client;
import cat.copernic.EasyTraza.repository.AlbaraClientRepository;
import cat.copernic.EasyTraza.repository.ClientRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Implementació del servei de clients. Conté la lògica de negoci per a les
 * operacions CRUD.
 */
@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository repository;
    private final AlbaraClientRepository albaraClientRepository;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(ClientServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori de clients
     */
    public ClientServiceImpl(ClientRepository repository,
            AlbaraClientRepository albaraClientRepository,
            MessageSource messageSource) {
        this.repository = repository;
        this.albaraClientRepository = albaraClientRepository;
        this.messageSource = messageSource;
    }

    /**
     * Retorna tots els clients del sistema, ordenats per nom i cognoms.
     *
     * @return llista de {@link ClientDTO}
     */
    @Override
    public List<ClientDTO> findAll() {
        log.info("Obtenint tots els clients");
        return repository.findAllByOrderByNomAscCognomsAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un client pel seu NIF.
     *
     * @param nif el NIF del client
     * @return el {@link ClientDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap client amb el NIF
     * indicat
     */
    @Override
    public ClientDTO findByNif(String nif) {
        log.info("Cercant client amb NIF: {}", nif);
        Client c = repository.findById(nif)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.client.notfound", new Object[]{nif}, LocaleContextHolder.getLocale())));
        return toDTO(c);
    }

    /**
     * Crea un nou client al sistema.
     *
     * @param dto les dades del nou client
     * @return el {@link ClientDTO} del client creat
     * @throws IllegalArgumentException si ja existeix un client amb el mateix
     * NIF
     */
    @Override
    public ClientDTO create(ClientDTO dto) {
        log.info("Creant client: {} {}", dto.getNom(), dto.getCognoms());
        if (repository.existsByNif(dto.getNif())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.client.exists", new Object[]{dto.getNif()}, LocaleContextHolder.getLocale()));
        }
        Client saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Actualitza les dades d'un client existent. El NIF no es pot modificar, ja
     * que és la clau primària.
     *
     * @param nif el NIF del client a actualitzar
     * @param dto les noves dades
     * @return el {@link ClientDTO} actualitzat
     * @throws EntityNotFoundException si no es troba cap client amb el NIF
     * indicat
     */
    @Override
    public ClientDTO update(String nif, ClientDTO dto) {
        log.info("Actualitzant client amb NIF: {}", nif);
        Client existing = repository.findById(nif)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.client.notfound", new Object[]{nif}, LocaleContextHolder.getLocale())));

        existing.setNom(dto.getNom());
        existing.setCognoms(dto.getCognoms());
        existing.setAdreca(dto.getAdreca());
        existing.setTelefon(dto.getTelefon());
        existing.setCorreuElectronic(dto.getCorreuElectronic());
        existing.setRegistreSanitari(dto.getRegistreSanitari());
        existing.setObservacions(dto.getObservacions());

        return toDTO(repository.save(existing));
    }

    /**
     * Elimina un client pel seu NIF.
     *
     * @param nif el NIF del client a eliminar
     * @throws EntityNotFoundException si no es troba cap client amb el NIF
     * indicat
     */
    @Override
    public void delete(String nif) {
        log.info("Eliminant client amb NIF: {}", nif);
        if (!repository.existsById(nif)) {
            throw new EntityNotFoundException(messageSource.getMessage("error.client.notfound", new Object[]{nif}, LocaleContextHolder.getLocale()));
        }
        if (albaraClientRepository.existsByClientNif(nif)) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.client.delete.has_albarans", null, LocaleContextHolder.getLocale()));
        }
        repository.deleteById(nif);
    }

    /**
     * Converteix una entitat {@link Client} a {@link ClientDTO}.
     *
     * @param c l'entitat
     * @return el DTO
     */
    private ClientDTO toDTO(Client c) {
        ClientDTO dto = new ClientDTO(c.getNif(), c.getNom(), c.getCognoms(), c.getAdreca(),
                c.getTelefon(), c.getCorreuElectronic(),
                c.getRegistreSanitari(), c.getObservacions());
        dto.setTeAlbarans(albaraClientRepository.existsByClientNif(c.getNif()));
        return dto;
    }

    /**
     * Converteix un {@link ClientDTO} a entitat {@link Client}.
     *
     * @param dto el DTO
     * @return l'entitat
     */
    private Client toEntity(ClientDTO dto) {
        return new Client(dto.getNif(), dto.getNom(), dto.getCognoms(), dto.getAdreca(),
                dto.getTelefon(), dto.getCorreuElectronic(),
                dto.getRegistreSanitari(), dto.getObservacions());
    }
}
