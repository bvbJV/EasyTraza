package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.AlbaraClientDTO;
import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import cat.copernic.EasyTraza.service.AlbaraClientService;
import cat.copernic.EasyTraza.service.ClientService;
import cat.copernic.EasyTraza.service.ProducteService;
import cat.copernic.EasyTraza.service.UsuariService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Controlador web (Thymeleaf) per a la gestió d'albarans de client.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/albara-client,
 * incloent l'operació de lliurament (PENDENT → LLIURAT).
 */
@Controller
@RequestMapping("/web/albara-client")
public class AlbaraClientWebController {

    private static final Logger log = LoggerFactory.getLogger(AlbaraClientWebController.class);

    private final AlbaraClientService service;
    private final ClientService clientService;
    private final ProducteService producteService;
    private final UsuariService usuariService;
    private final MessageSource messageSource;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param service         servei d'albarans de client
     * @param clientService   servei de clients (per als selects del formulari)
     * @param producteService servei de productes (per als selects de línia)
     * @param usuariService   servei d'usuaris/operaris (per als selects de línia)
     */
    public AlbaraClientWebController(AlbaraClientService service,
                                      ClientService clientService,
                                      ProducteService producteService,
                                      UsuariService usuariService,
                                      MessageSource messageSource) {
        this.service         = service;
        this.clientService   = clientService;
        this.producteService = producteService;
        this.usuariService   = usuariService;
        this.messageSource   = messageSource;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /**
     * Afegeix al model les llistes necessàries per als selects del formulari.
     *
     * @param model el model Thymeleaf
     */
    private void omplirSelects(Model model) {
        model.addAttribute("clients",  clientService.findAll());
        model.addAttribute("productes", producteService.findAll());
        model.addAttribute("operaris", usuariService.findAll());
    }

    // ── Llistat ───────────────────────────────────────────────────────────────

    /**
     * Mostra el llistat complet d'albarans de client.
     *
     * @param model el model Thymeleaf
     * @return la vista "albara-client-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat d'albarans de client");
        model.addAttribute("albarans", service.findAll());
        return "albara-client-list";
    }

    // ── Creació ───────────────────────────────────────────────────────────────

    /**
     * Mostra el formulari per crear un nou albarà de client.
     * La data i hora s'inicialitza a l'instant actual (sense segons).
     *
     * @param model el model Thymeleaf
     * @return la vista "albara-client-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        AlbaraClientDTO dto = new AlbaraClientDTO();
        dto.setDataHora(LocalDateTime.now().withSecond(0).withNano(0));
        model.addAttribute("albara", dto);
        model.addAttribute("accio", "Crear");
        omplirSelects(model);
        return "albara-client-form";
    }

    /**
     * Processa el formulari de creació d'un nou albarà de client.
     *
     * @param dto               dades del formulari
     * @param bindingResult     resultat de la validació
     * @param model             el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("albara") AlbaraClientDTO dto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            omplirSelects(model);
            return "albara-client-form";
        }
        try {
            AlbaraClientDTO creat = service.create(dto);
            String msg = messageSource.getMessage("flash.albaraclient.created", new Object[]{creat.getId()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            omplirSelects(model);
            return "albara-client-form";
        }
        return "redirect:/web/albara-client";
    }

    // ── Edició ────────────────────────────────────────────────────────────────

    /**
     * Mostra el formulari per editar un albarà de client existent.
     * Si l'albarà ja és LLIURAT, redirigeix al llistat amb un missatge d'error.
     *
     * @param id                 l'identificador de l'albarà
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "albara-client-form", o redirect al llistat si no es pot editar
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            AlbaraClientDTO dto = service.findById(id);
            if (dto.getEstat() == EstatAlbaraClient.LLIURAT) {
                String errorMsg = messageSource.getMessage("error.albaraclient.edit_delivered", new Object[]{id}, LocaleContextHolder.getLocale());
                redirectAttributes.addFlashAttribute("missatgeError", errorMsg);
                return "redirect:/web/albara-client";
            }
            model.addAttribute("albara", dto);
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-client-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/albara-client";
        }
    }

    /**
     * Processa el formulari d'edició d'un albarà de client.
     *
     * @param id                 l'identificador de l'albarà
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(@PathVariable Long id,
                          @Valid @ModelAttribute("albara") AlbaraClientDTO dto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-client-form";
        }
        try {
            service.update(id, dto);
            String msg = messageSource.getMessage("flash.albaraclient.updated", new Object[]{id}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-client-form";
        }
        return "redirect:/web/albara-client";
    }

    // ── Eliminació ────────────────────────────────────────────────────────────

    /**
     * Elimina un albarà de client per id. Només s'eliminen albarans PENDENT.
     *
     * @param id                 l'identificador de l'albarà
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            String msg = messageSource.getMessage("flash.albaraclient.deleted", new Object[]{id}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/albara-client";
    }

    // ── Lliurament ────────────────────────────────────────────────────────────

    /**
     * Marca un albarà de client com a LLIURAT.
     * Acció irreversible: un albarà lliurat no pot ser modificat ni eliminat.
     *
     * @param id                 l'identificador de l'albarà
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/lliurar")
    public String lliurar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.lliurar(id);
            String msg = messageSource.getMessage("flash.albaraclient.delivered", new Object[]{id}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/albara-client";
    }
}
