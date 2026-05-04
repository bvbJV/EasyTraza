package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.dto.LiniaAlbaraProveidorDTO;
import cat.copernic.EasyTraza.model.AlbaraProveidor;
import cat.copernic.EasyTraza.model.LiniaAlbaraProveidor;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.AlbaraProveidorRepository;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementació del servei d'albarans de proveïdor.
 * Conté la lògica de negoci per a les operacions CRUD, incloent la gestió
 * dels lots associats a cada albarà.
 */
@Service
public class AlbaraProveidorServiceImpl implements AlbaraProveidorService {

    private final AlbaraProveidorRepository repository;
    private final ProveidorRepository proveidorRepository;
    private final MateriaPrimeraRepository materiaPrimeraRepository;

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     * @param repository              el repositori d'albarans de proveïdor
     * @param proveidorRepository     el repositori de proveïdors
     * @param materiaPrimeraRepository el repositori de matèries primeres
     */
    public AlbaraProveidorServiceImpl(AlbaraProveidorRepository repository,
                                       ProveidorRepository proveidorRepository,
                                       MateriaPrimeraRepository materiaPrimeraRepository) {
        this.repository = repository;
        this.proveidorRepository = proveidorRepository;
        this.materiaPrimeraRepository = materiaPrimeraRepository;
    }

    /**
     * Retorna tots els albarans de proveïdor del sistema.
     * @return llista de {@link AlbaraProveidorDTO}
     */
    @Override
    @Transactional(readOnly = true)
    public List<AlbaraProveidorDTO> findAll() {
        log.info("Obtenint tots els albarans de proveïdor");
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un albarà de proveïdor per identificador.
     * @param id l'identificador de l'albarà
     * @return el {@link AlbaraProveidorDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap albarà amb l'id indicat
     */
    @Override
    @Transactional(readOnly = true)
    public AlbaraProveidorDTO findById(Long id) {
        log.info("Cercant albarà de proveïdor amb id: {}", id);
        AlbaraProveidor albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Albarà de proveïdor no trobat amb id: " + id));
        return toDTO(albara);
    }

    /**
     * Crea un nou albarà de proveïdor amb els seus lots.
     * @param dto les dades del nou albarà
     * @return el {@link AlbaraProveidorDTO} de l'albarà creat
     * @throws EntityNotFoundException si el proveïdor o alguna matèria primera no existeix
     */
    @Override
@Transactional
public AlbaraProveidorDTO create(AlbaraProveidorDTO dto) {
    log.info("Creant albarà de proveïdor per a proveïdor id: {}", dto.getProveidorId());

    Proveidor proveidor;

    if (dto.getProveidorId() != null) {
        proveidor = proveidorRepository.findById(dto.getProveidorId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Proveïdor no trobat amb id: " + dto.getProveidorId()));
    } else {
        // Proveidor nou detectat per OCR — el creem ara al desar
        proveidor = new Proveidor();
        proveidor.setNom(dto.getNomProveidorNou() != null ? dto.getNomProveidorNou() : "(desconegut)");
        String cif = (dto.getCifProveidorNou() != null && !dto.getCifProveidorNou().isBlank())
                ? dto.getCifProveidorNou().toUpperCase()
                : "OCR-" + System.currentTimeMillis();
        proveidor.setCif(cif);
        proveidor.setAdreca("(pendent de completar)");
        proveidor = proveidorRepository.save(proveidor);
        log.info("Proveïdor nou creat al desar: nom={}, cif={}", proveidor.getNom(), proveidor.getCif());
    }

    AlbaraProveidor albara = new AlbaraProveidor(null, dto.getDataRecepcio(), proveidor);
    afegirLots(albara, dto);
    return toDTO(repository.save(albara));
}

    /**
     * Actualitza les dades d'un albarà de proveïdor existent.
     * Substitueix completament els lots anteriors pels nous.
     * @param id  l'identificador de l'albarà a actualitzar
     * @param dto les noves dades
     * @return el {@link AlbaraProveidorDTO} actualitzat
     * @throws EntityNotFoundException si l'albarà, el proveïdor o alguna matèria primera no existeix
     */
    @Override
    @Transactional
    public AlbaraProveidorDTO update(Long id, AlbaraProveidorDTO dto) {
        log.info("Actualitzant albarà de proveïdor amb id: {}", id);
        AlbaraProveidor albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Albarà de proveïdor no trobat amb id: " + id));

        Proveidor proveidor = proveidorRepository.findById(dto.getProveidorId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Proveïdor no trobat amb id: " + dto.getProveidorId()));

        albara.setDataRecepcio(dto.getDataRecepcio());
        albara.setProveidor(proveidor);

        // Substitueix els lots existents pels nous
        albara.getLinies().clear();
        afegirLots(albara, dto);

        return toDTO(repository.save(albara));
    }

    /**
     * Elimina un albarà de proveïdor per identificador.
     * @param id l'identificador de l'albarà a eliminar
     * @throws EntityNotFoundException si no es troba cap albarà amb l'id indicat
     */
    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminant albarà de proveïdor amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Albarà de proveïdor no trobat amb id: " + id);
        }
        repository.deleteById(id);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    /**
     * Afegeix els lots del DTO a l'entitat albarà, resolent les referències
     * a matèria primera des del repositori.
     * @param albara l'entitat albarà destí
     * @param dto    el DTO amb els lots a afegir
     */
    private void afegirLots(AlbaraProveidor albara, AlbaraProveidorDTO dto) {
    for (LiniaAlbaraProveidorDTO ldto : dto.getLots()) {
        MateriaPrimera mp;

        if (ldto.getMateriaPrimeraId() != null) {
            mp = materiaPrimeraRepository.findById(ldto.getMateriaPrimeraId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Matèria primera no trobada amb id: " + ldto.getMateriaPrimeraId()));
        } else {
            // Matèria primera nova detectada per OCR — la creem ara al desar
            mp = new MateriaPrimera();
            mp.setNom(ldto.getNomMateriaPrimeraNova() != null
                    ? ldto.getNomMateriaPrimeraNova() : "(desconeguda)");
            mp.setDescripcio("(creat automàticament per OCR)");
            mp = materiaPrimeraRepository.save(mp);
            log.info("Matèria primera nova creada al desar: nom={}", mp.getNom());
        }

        LiniaAlbaraProveidor linia = new LiniaAlbaraProveidor(
                null, ldto.getIdLot(), mp, ldto.getQuantitat(), albara);
        albara.getLinies().add(linia);
    }
}

    /**
     * Converteix una entitat {@link AlbaraProveidor} a {@link AlbaraProveidorDTO}.
     * @param a l'entitat
     * @return el DTO
     */
    private AlbaraProveidorDTO toDTO(AlbaraProveidor a) {
        AlbaraProveidorDTO dto = new AlbaraProveidorDTO(
                a.getId(),
                a.getDataRecepcio(),
                a.getProveidor().getId(),
                a.getProveidor().getNom());
        dto.setLots(a.getLinies().stream()
                .map(l -> new LiniaAlbaraProveidorDTO(
                        l.getId(),
                        l.getIdLot(),
                        l.getMateriaPrimera().getId(),
                        l.getMateriaPrimera().getNom(),
                        l.getQuantitat()))
                .collect(Collectors.toList()));
        return dto;
    }
}