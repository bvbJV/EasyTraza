package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.MateriaPrimeraDTO;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.repository.LotRepository;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementació del servei de matèries primeres. Conté la lògica de negoci per
 * a les operacions CRUD.
 */
@Service
public class MateriaPrimeraServiceImpl implements MateriaPrimeraService {

    private final MateriaPrimeraRepository repository;
    private final LotRepository lotRepository;
    private final MessageSource messageSource;

    private static final Logger log = LoggerFactory.getLogger(MateriaPrimeraServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori de matèries primeres
     * @param lotRepository el repositori de lots (per comprovar associacions)
     */
    public MateriaPrimeraServiceImpl(MateriaPrimeraRepository repository,
            LotRepository lotRepository,
            MessageSource messageSource) {
        this.repository = repository;
        this.lotRepository = lotRepository;
        this.messageSource = messageSource;
    }

    /**
     * Obté totes les matèries primeres disponibles.
     *
     * @return llista de {@link MateriaPrimeraDTO}
     */
    @Override
    public List<MateriaPrimeraDTO> findAll() {
        log.info("Obtenint totes les matèries primeres");
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca una matèria primera pel seu identificador.
     *
     * @param id identificador de la matèria primera
     * @return {@link MateriaPrimeraDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap registre amb aquest id
     */
    @Override
    public MateriaPrimeraDTO findById(Long id) {
        log.info("Cercant matèria primera amb id: {}", id);
        MateriaPrimera mp = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.materiaprimera.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));
        return toDTO(mp);
    }

    /**
     * Crea una nova matèria primera a partir d'un DTO.
     *
     * @param dto dades de la matèria primera a crear
     * @return {@link MateriaPrimeraDTO} creat
     */
    @Override
    public MateriaPrimeraDTO create(MateriaPrimeraDTO dto) {
        log.info("Creant matèria primera: {}", dto.getNom());
        if (repository.existsByNom(dto.getNom())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.materiaprimera.exists", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale()));
        }
        MateriaPrimera saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Actualitza una matèria primera existent.
     *
     * @param id identificador de la matèria primera
     * @param dto noves dades a actualitzar
     * @return {@link MateriaPrimeraDTO} actualitzat
     * @throws EntityNotFoundException si no existeix la matèria primera
     */
    @Override
    public MateriaPrimeraDTO update(Long id, MateriaPrimeraDTO dto) {
        log.info("Actualitzant matèria primera amb id: {}", id);
        MateriaPrimera existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.materiaprimera.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));

        if (repository.existsByNomAndIdNot(dto.getNom(), id)) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.materiaprimera.exists_other", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale()));
        }
        existing.setNom(dto.getNom());
        existing.setDescripcio(dto.getDescripcio());
        return toDTO(repository.save(existing));
    }

    /**
     * Elimina una matèria primera pel seu identificador. Comprova primer que no
     * tingui lots associats per evitar errors d'integritat referencial.
     *
     * @param id identificador de la matèria primera
     * @throws EntityNotFoundException si no existeix la matèria primera
     * @throws IllegalStateException si la matèria primera té lots associats i
     * no es pot eliminar
     */
    @Override
    public void delete(Long id) {
        log.info("Eliminant matèria primera amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    messageSource.getMessage("error.materiaprimera.notfound", new Object[]{id}, LocaleContextHolder.getLocale()));
        }
        if (lotRepository.existsByMateriaPrimeraId(id)) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.materiaprimera.delete.has_lots", null, LocaleContextHolder.getLocale()));
        }
        repository.deleteById(id);
    }

    /**
     * Converteix una entitat {@link MateriaPrimera} a
     * {@link MateriaPrimeraDTO}. Calcula {@code teLots} consultant si existeix
     * algun lot associat.
     *
     * @param mp l'entitat
     * @return el DTO corresponent
     */
    private MateriaPrimeraDTO toDTO(MateriaPrimera mp) {
        MateriaPrimeraDTO dto = new MateriaPrimeraDTO(mp.getId(), mp.getNom(), mp.getDescripcio());
        dto.setTeLots(lotRepository.existsByMateriaPrimeraId(mp.getId()));
        return dto;
    }

    /**
     * Converteix un {@link MateriaPrimeraDTO} a entitat {@link MateriaPrimera}.
     *
     * @param dto el DTO
     * @return l'entitat
     */
    private MateriaPrimera toEntity(MateriaPrimeraDTO dto) {
        return new MateriaPrimera(null, dto.getNom(), dto.getDescripcio());
    }
}
