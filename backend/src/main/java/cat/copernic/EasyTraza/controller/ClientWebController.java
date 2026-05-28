package cat.copernic.EasyTraza.controller;

/**
 * @author [bharr]
 */
import cat.copernic.EasyTraza.dto.ClientDTO;
import cat.copernic.EasyTraza.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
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
 * Controlador web (Thymeleaf) per a la gestió de clients.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/clients.
 */
@Controller
@RequestMapping("/web/clients")
public class ClientWebController {

    private final ClientService service;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(ClientWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service el servei de clients
     */
    public ClientWebController(ClientService service, MessageSource messageSource) {
        this.service = service;
        this.messageSource = messageSource;
    }

    /**
     * Mostra el llistat complet de clients.
     * @param model el model Thymeleaf
     * @return la vista "client-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat de clients");
        model.addAttribute("clients", service.findAll());
        return "client-list";
    }

    /**
     * Mostra el formulari per crear un nou client.
     * @param model el model Thymeleaf
     * @return la vista "client-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new ClientDTO());
        model.addAttribute("accio", "Crear");
        return "client-form";
    }

    /**
     * Processa el formulari de creació d'un nou client.
     * Si hi ha errors de validació, torna al formulari amb els missatges d'error.
     * @param dto les dades del formulari
     * @param bindingResult resultat de la validació
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("client") ClientDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "client-form";
        }
        try {
            service.create(dto);
            String msg = messageSource.getMessage("flash.client.created", new Object[]{dto.getNom(), dto.getCognoms()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "client-form";
        }
        return "redirect:/web/clients";
    }

    /**
     * Mostra el formulari per editar un client existent.
     * @param nif el NIF del client
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "client-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{nif}/editar")
    public String showEditForm(@PathVariable String nif, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("client", service.findByNif(nif));
            model.addAttribute("accio", "Editar");
            return "client-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/clients";
        }
    }

    /**
     * Processa el formulari d'edició d'un client.
     * El NIF no és modificable, ja que és la clau primària.
     * Si hi ha errors de validació, torna al formulari.
     * @param nif el NIF del client
     * @param dto les noves dades
     * @param bindingResult resultat de la validació
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{nif}/editar")
    public String update(
            @PathVariable String nif,
            @Valid @ModelAttribute("client") ClientDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "client-form";
        }
        try {
            service.update(nif, dto);
            String msg = messageSource.getMessage("flash.client.updated", new Object[]{dto.getNom(), dto.getCognoms()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "client-form";
        }
        return "redirect:/web/clients";
    }

    /**
     * Elimina un client pel seu NIF.
     * Si no es troba, redirigeix al llistat amb missatge d'error.
     * @param nif el NIF del client
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{nif}/eliminar")
    public String delete(@PathVariable String nif, RedirectAttributes redirectAttributes) {
        try {
            ClientDTO dto = service.findByNif(nif);
            service.delete(nif);
            String msg = messageSource.getMessage("flash.client.deleted", new Object[]{dto.getNom(), dto.getCognoms()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/clients";
    }
}