package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.LotDTO;
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.Lot;
import cat.copernic.EasyTraza.repository.LotRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO;

/**
 * Implementació del servei de gestió de lots. Conté la lògica de negoci per a
 * RF10 (iniciar lot) i RF11 (finalitzar lot).
 */
@Service
public class LotServiceImpl implements LotService {

    private static final Logger log = LoggerFactory.getLogger(LotServiceImpl.class);

    private final LotRepository lotRepository;

    /**
     * Constructor amb injecció del repositori de lots.
     *
     * @param lotRepository repositori JPA dels lots
     */
    public LotServiceImpl(LotRepository lotRepository) {
        this.lotRepository = lotRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<LotDTO> findAll() {
        log.info("Obtenint tots els lots");
        return lotRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<LotDTO> findByEstat(EstatLot estat) {
        log.info("Obtenint lots amb estat: {}", estat);
        return lotRepository.findByEstat(estat).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<LotDTO> findByEstatIMaterial(EstatLot estat, Long materiaPrimeraId) {
        log.info("Obtenint lots amb estat {} i matèria primera id {}", estat, materiaPrimeraId);
        return lotRepository.findByMateriaPrimeraIdAndEstat(materiaPrimeraId, estat).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public LotDTO findById(Long id) {
        log.info("Cercant lot amb id: {}", id);
        return toDTO(lotRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lot no trobat amb id: " + id)));
    }

    /**
     * {@inheritDoc} Tanca automàticament qualsevol lot OBERT de la mateixa
     * matèria primera.
     */
    @Override
    @Transactional
    public LotDTO iniciarLot(Long id) {
        log.info("Iniciant lot amb id: {}", id);
        Lot lot = lotRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lot no trobat amb id: " + id));

        if (lot.getEstat() != EstatLot.EN_ESTOC) {
            throw new IllegalStateException(
                    "El lot " + lot.getIdLot() + " no es troba en estat EN_ESTOC (estat actual: " + lot.getEstat() + ")");
        }

        // Tancar automàticament qualsevol lot OBERT de la mateixa matèria primera
        lotRepository.findFirstByMateriaPrimeraIdAndEstat(
                lot.getMateriaPrimera().getId(), EstatLot.OBERT)
                .ifPresent(lotAnterior -> {
                    log.info("Tancant lot anterior OBERT id: {} ({})", lotAnterior.getId(), lotAnterior.getIdLot());
                    lotAnterior.setEstat(EstatLot.ACABAT);
                    lotAnterior.setDataAcabament(LocalDate.now());
                    lotRepository.save(lotAnterior);
                });

        lot.setEstat(EstatLot.OBERT);
        lot.setDataObertura(LocalDate.now());
        Lot lotDesat = lotRepository.save(lot);
        log.info("Lot {} iniciat correctament", lot.getIdLot());
        return toDTO(lotDesat);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public LotDTO finalitzarLot(Long id) {
        log.info("Finalitzant lot amb id: {}", id);
        Lot lot = lotRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lot no trobat amb id: " + id));

        if (lot.getEstat() != EstatLot.OBERT) {
            throw new IllegalStateException(
                    "El lot " + lot.getIdLot() + " no es troba en estat OBERT (estat actual: " + lot.getEstat() + ")");
        }

        lot.setEstat(EstatLot.ACABAT);
        lot.setDataAcabament(LocalDate.now());
        Lot lotDesat = lotRepository.save(lot);
        log.info("Lot {} finalitzat correctament", lot.getIdLot());
        return toDTO(lotDesat);
    }

    // ── Helper ───────────────────────────────────────────────────────────────
    /**
     * Converteix una entitat {@link Lot} al seu {@link LotDTO} corresponent.
     *
     * @param lot l'entitat a convertir
     * @return el DTO resultant
     */
    private LotDTO toDTO(Lot lot) {
        return new LotDTO(
                lot.getId(),
                lot.getIdLot(),
                lot.getEstat(),
                lot.getMateriaPrimera().getId(),
                lot.getMateriaPrimera().getNom(),
                lot.getProveidor().getCif(),
                lot.getProveidor().getNom(),
                lot.getDataCaducitat(),
                lot.getDataObertura(),
                lot.getDataAcabament()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<LlistatLotLiniaDTO> getLlistatPerLot(Long lotId) {
        log.info("Obtenint llistat de producció per al lot amb id: {}", lotId);

        // Comprovem que el lot existeix abans de fer la query
        if (!lotRepository.existsById(lotId)) {
            throw new EntityNotFoundException("Lot no trobat amb id: " + lotId);
        }

        List<LlistatLotLiniaDTO> resultat = lotRepository.findLlistatPerLot(lotId);
        log.info("Llistat del lot #{}: {} línies trobades", lotId, resultat.size());
        return resultat;
    }
}
