package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.GraficRespostaDTO;
import cat.copernic.EasyTraza.dto.ProducteDTO;
import cat.copernic.EasyTraza.service.AlbaraClientService;
import cat.copernic.EasyTraza.service.ProducteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador web per al gràfic mensual de productes (RF23). Exposa la pàgina
 * HTML i un endpoint JSON per a actualitzacions dinàmiques.
 */
@Controller
@RequestMapping("/web/grafic-mensual")
public class GraficMensualWebController {

    private static final Logger log
            = LoggerFactory.getLogger(GraficMensualWebController.class);

    private final AlbaraClientService albaraClientService;
    private final ProducteService producteService;

    public GraficMensualWebController(AlbaraClientService albaraClientService,
            ProducteService producteService) {
        this.albaraClientService = albaraClientService;
        this.producteService = producteService;
    }

    /**
     * Pàgina del gràfic mensual.
     */
    @GetMapping
    public String pagina(Model model) {
        log.info("Mostrant pàgina gràfic mensual");
        model.addAttribute("productes", producteService.findAll());
        return "grafic-mensual";
    }

    /**
     * Endpoint JSON per a les dades del gràfic. Invocat per fetch() des del
     * navegador en canviar els filtres.
     *
     * @param any any del mes consultat
     * @param mes mes (1–12) consultat
     * @param producteId id del producte, o null per a tots
     */
    @GetMapping("/dades")
    @ResponseBody
    public GraficRespostaDTO dades(@RequestParam int any,
            @RequestParam int mes,
            @RequestParam(required = false) Long producteId) {
        String etiqueta = "Tots els productes";
        if (producteId != null) {
            try {
                ProducteDTO p = producteService.findById(producteId);
                etiqueta = p.getNom();
            } catch (Exception e) {
                log.warn("Producte no trobat amb id: {}", producteId);
            }
        }
        return albaraClientService.getGraficMensual(any, mes, producteId, etiqueta);
    }
}
