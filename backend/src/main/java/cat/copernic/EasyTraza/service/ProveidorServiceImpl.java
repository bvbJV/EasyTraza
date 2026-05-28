package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProveidorDTO;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.AlbaraProveidorRepository;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Implementació del servei de proveïdors.
 * Conté la lògica de negoci per a les operacions CRUD.
 */
@Service
public class ProveidorServiceImpl implements ProveidorService {

    private final ProveidorRepository repository;
    private final AlbaraProveidorRepository albaraProveidorRepository;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(ProveidorServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository                 el repositori de proveïdors
     * @param albaraProveidorRepository  el repositori d'albarans de proveïdor
     */
    public ProveidorServiceImpl(ProveidorRepository repository,
                                AlbaraProveidorRepository albaraProveidorRepository,
                                MessageSource messageSource) {
        this.repository                = repository;
        this.albaraProveidorRepository = albaraProveidorRepository;
        this.messageSource = messageSource;
    }


    /**
     * Retorna tots els proveïdors del sistema.
     * @return llista de {@link ProveidorDTO}
     */
    @Override
    public List<ProveidorDTO> findAll() {
        log.info("Obtenint tots els proveïdors");
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un proveïdor pel seu CIF.
     * @param cif el CIF del proveïdor
     * @return el {@link ProveidorDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap proveïdor amb el CIF indicat
     */
    @Override
    public ProveidorDTO findById(String cif) {
        log.info("Cercant proveïdor amb CIF: {}", cif);
        Proveidor p = repository.findById(cif)
                .orElseThrow(() -> new EntityNotFoundException(
                        messageSource.getMessage("error.proveidor.notfound", new Object[]{cif}, LocaleContextHolder.getLocale())));
        return toDTO(p);
    }

    /**
     * Crea un nou proveïdor al sistema.
     * @param dto les dades del nou proveïdor
     * @return el {@link ProveidorDTO} del proveïdor creat
     * @throws IllegalArgumentException si ja existeix un proveïdor amb el mateix CIF
     */
    @Override
    public ProveidorDTO create(ProveidorDTO dto) {
        log.info("Creant proveïdor: {}", dto.getNom());
        if (repository.existsById(dto.getCif())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.proveidor.exists", new Object[]{dto.getCif()}, LocaleContextHolder.getLocale()));
        }
        Proveidor saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Actualitza les dades d'un proveïdor existent.
     * @param cif el CIF del proveïdor a actualitzar
     * @param dto les noves dades
     * @return el {@link ProveidorDTO} actualitzat
     * @throws EntityNotFoundException  si no es troba cap proveïdor amb el CIF indicat
     * @throws IllegalArgumentException si el nou CIF ja pertany a un altre proveïdor
     */
    @Override
    public ProveidorDTO update(String cif, ProveidorDTO dto) {
        log.info("Actualitzant proveïdor amb CIF: {}", cif);
        Proveidor existing = repository.findById(cif)
                .orElseThrow(() -> new EntityNotFoundException(
                        messageSource.getMessage("error.proveidor.notfound", new Object[]{cif}, LocaleContextHolder.getLocale())));

        if (!existing.getCif().equals(dto.getCif()) && repository.existsById(dto.getCif())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.proveidor.exists_other", new Object[]{dto.getCif()}, LocaleContextHolder.getLocale()));
        }

        existing.setCif(dto.getCif());
        existing.setNom(dto.getNom());
        existing.setAdreca(dto.getAdreca());
        existing.setRegistreSanitari(dto.getRegistreSanitari());
        return toDTO(repository.save(existing));
    }

    /**
     * Elimina un proveïdor pel seu CIF.
     * @param cif el CIF del proveïdor a eliminar
     * @throws EntityNotFoundException si no es troba cap proveïdor amb el CIF indicat
     */
    @Override
    public void delete(String cif) {
        log.info("Eliminant proveïdor amb CIF: {}", cif);
        if (!repository.existsById(cif)) {
            throw new EntityNotFoundException(
                    messageSource.getMessage("error.proveidor.notfound", new Object[]{cif}, LocaleContextHolder.getLocale()));
        }
        repository.deleteById(cif);
    }

    /**
     * Converteix una entitat {@link Proveidor} a {@link ProveidorDTO}.
     * Calcula {@code teAlbarans} consultant si existeix algun albarà associat.
     *
     * @param p l'entitat
     * @return el DTO corresponent
     */
    private ProveidorDTO toDTO(Proveidor p) {
        ProveidorDTO dto = new ProveidorDTO(
                p.getCif(), p.getNom(), p.getAdreca(), p.getRegistreSanitari());
        dto.setTeAlbarans(albaraProveidorRepository.existsByProveidorCif(p.getCif()));
        return dto;
    }

    /**
     * Converteix un {@link ProveidorDTO} a entitat {@link Proveidor}.
     * @param dto el DTO
     * @return l'entitat
     */
    private Proveidor toEntity(ProveidorDTO dto) {
        return new Proveidor(dto.getCif(), dto.getNom(), dto.getAdreca(), dto.getRegistreSanitari());
    }
}