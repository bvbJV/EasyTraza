package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.LlistatLotLiniaDTO;
import cat.copernic.EasyTraza.dto.LotDTO;
import cat.copernic.EasyTraza.service.LotService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador web (Thymeleaf) per al llistat de traçabilitat per lot (RF20).
 * Gestiona la vista HTML sota la ruta /web/tracabilitat.
 */
@Controller
@RequestMapping("/web/tracabilitat")
public class LlistatLotWebController {

    private static final Logger log = LoggerFactory.getLogger(LlistatLotWebController.class);

    private final LotService lotService;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param lotService el servei de lots
     */
    public LlistatLotWebController(LotService lotService) {
        this.lotService = lotService;
    }

    /**
     * Mostra la pàgina de traçabilitat per lot. Si s'indica un lotId, carrega
     * les línies de producció associades. Si no, mostra únicament el
     * desplegable de lots buit.
     *
     * @param lotId identificador del lot seleccionat (opcional)
     * @param model el model Thymeleaf
     * @return la vista "tracabilitat"
     */
    @GetMapping
    public String llistat(
            @RequestParam(required = false) Long lotId,
            Model model) {

        List<LotDTO> lots = lotService.findAll();
        model.addAttribute("lots", lots);
        model.addAttribute("lotIdSeleccionat", lotId);

        if (lotId != null) {
            try {
                List<LlistatLotLiniaDTO> linies = lotService.getLlistatPerLot(lotId);
                model.addAttribute("linies", linies);
                log.info("Traçabilitat: lot #{} → {} línies", lotId, linies.size());
            } catch (EntityNotFoundException e) {
                model.addAttribute("missatgeError", e.getMessage());
                log.warn("Lot no trobat per a traçabilitat: {}", e.getMessage());
            }
        }

        return "tracabilitat";
    }
}
