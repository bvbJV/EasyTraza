package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.LotDTO;
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.service.LotService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO;

/**
 * Controlador REST per a la gestió de lots. Exposa els endpoints de consulta
 * (RF20/RF22) i de canvi d'estat (RF10, RF11). Base path: /api/lots
 */
@RestController
@RequestMapping("/api/lots")
public class LotApiController {

    private static final Logger log = LoggerFactory.getLogger(LotApiController.class);

    private final LotService lotService;

    /**
     * Constructor amb injecció del servei de lots.
     *
     * @param lotService el servei de lots
     */
    public LotApiController(LotService lotService) {
        this.lotService = lotService;
    }

    /**
     * Retorna la llista de lots, opcionalment filtrada per estat i/o matèria
     * primera.
     *
     * @param estat filtre opcional per estat (EN_ESTOC, OBERT, ACABAT)
     * @param materiaPrimeraId filtre opcional per id de matèria primera
     * @return 200 OK amb la llista de {@link LotDTO}
     */
    @GetMapping
    public ResponseEntity<List<LotDTO>> llistar(
            @RequestParam(required = false) EstatLot estat,
            @RequestParam(required = false) Long materiaPrimeraId) {

        List<LotDTO> lots;
        if (estat != null && materiaPrimeraId != null) {
            lots = lotService.findByEstatIMaterial(estat, materiaPrimeraId);
        } else if (estat != null) {
            lots = lotService.findByEstat(estat);
        } else {
            lots = lotService.findAll();
        }
        return ResponseEntity.ok(lots);
    }

    /**
     * Retorna el detall d'un lot per identificador.
     *
     * @param id l'identificador del lot
     * @return 200 OK amb el {@link LotDTO}, o 404 si no existeix
     */
    @GetMapping("/{id}")
    public ResponseEntity<LotDTO> detall(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(lotService.findById(id));
        } catch (EntityNotFoundException e) {
            log.warn("Lot no trobat: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Inicia un lot (EN_ESTOC → OBERT). RF10. Si existeix un lot OBERT de la
     * mateixa matèria primera, el tanca automàticament.
     *
     * @param id l'identificador del lot a iniciar
     * @return 200 OK amb el lot actualitzat, 404 si no existeix, 400 si l'estat
     * és incorrecte
     */
    @PostMapping("/{id}/iniciar")
    public ResponseEntity<?> iniciar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(lotService.iniciarLot(id));
        } catch (EntityNotFoundException e) {
            log.warn("Lot no trobat en iniciar: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.warn("Estat incorrecte en iniciar lot {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Finalitza un lot (OBERT → ACABAT). RF11.
     *
     * @param id l'identificador del lot a finalitzar
     * @return 200 OK amb el lot actualitzat, 404 si no existeix, 400 si l'estat
     * és incorrecte
     */
    @PostMapping("/{id}/finalitzar")
    public ResponseEntity<?> finalitzar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(lotService.finalitzarLot(id));
        } catch (EntityNotFoundException e) {
            log.warn("Lot no trobat en finalitzar: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.warn("Estat incorrecte en finalitzar lot {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Retorna el llistat de traçabilitat d'un lot (RF20). Inclou: producte
     * fabricat, quantitat, client, número d'albarà i data.
     *
     * @param id identificador intern del lot
     * @return 200 OK amb la llista de línies, o 404 si el lot no existeix
     */
    @GetMapping("/{id}/llistat")
    public ResponseEntity<List<LlistatLotLiniaDTO>> llistatPerLot(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(lotService.getLlistatPerLot(id));
        } catch (EntityNotFoundException e) {
            log.warn("Lot no trobat per al llistat: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
