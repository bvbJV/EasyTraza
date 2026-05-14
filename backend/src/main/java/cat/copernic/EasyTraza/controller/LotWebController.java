package cat.copernic.EasyTraza.controller;

import cat.copernic.EasyTraza.dto.LotDTO;
import cat.copernic.EasyTraza.service.LotService;
import cat.copernic.EasyTraza.service.MateriaPrimeraService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador web (Thymeleaf) per al llistat de lots.
 * Gestiona la vista HTML sota la ruta /web/lots.
 * Implementa RF21 (ordenació) i RF22 (filtratge) via JavaScript al frontend.
 */
@Controller
@RequestMapping("/web/lots")
public class LotWebController {

    private static final Logger log = LoggerFactory.getLogger(LotWebController.class);

    private final LotService lotService;
    private final MateriaPrimeraService materiaPrimeraService;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param lotService           el servei de lots
     * @param materiaPrimeraService el servei de matèries primeres (per al desplegable de filtre)
     */
    public LotWebController(LotService lotService,
                             MateriaPrimeraService materiaPrimeraService) {
        this.lotService            = lotService;
        this.materiaPrimeraService = materiaPrimeraService;
    }

    /**
     * Mostra el llistat complet de lots amb suport de filtratge i ordenació.
     * Els filtres RF22 i l'ordenació RF21 es gestionen al frontend via JavaScript.
     *
     * @param model el model Thymeleaf
     * @return la vista "lot-list"
     */
    @GetMapping
    public String llistar(Model model) {
        log.info("Mostrant llistat de lots");
        List<LotDTO> lots = lotService.findAll();
        model.addAttribute("lots", lots);
        model.addAttribute("materiesPrimeres", materiaPrimeraService.findAll());
        log.info("Total lots carregats: {}", lots.size());
        return "lot-list";
    }
}