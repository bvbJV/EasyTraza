package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.MateriaPrimeraDTO;
import cat.copernic.EasyTraza.service.MateriaPrimeraService;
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
 * Controlador web (Thymeleaf) per a la gestió de matèries primeres.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/materies-primeres.
 */
@Controller
@RequestMapping("/web/materies-primeres")
public class MateriaPrimeraWebController {

    private final MateriaPrimeraService service;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(MateriaPrimeraWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service el servei de matèries primeres
     */
    public MateriaPrimeraWebController(MateriaPrimeraService service, MessageSource messageSource) {
        this.service = service;
        this.messageSource = messageSource;
    }

    /**
     * Mostra el llistat complet de matèries primeres.
     * @param model el model Thymeleaf
     * @return la vista "materia-primera-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat de matèries primeres");
        model.addAttribute("materies", service.findAll());
        return "materia-primera-list";
    }

    /**
     * Mostra el formulari per crear una nova matèria primera.
     * @param model el model Thymeleaf
     * @return la vista "materia-primera-form"
     */
    @GetMapping("/nova")
    public String showCreateForm(Model model) {
        model.addAttribute("materiaPrimera", new MateriaPrimeraDTO());
        model.addAttribute("accio", "Crear");
        return "materia-primera-form";
    }

    /**
     * Processa el formulari de creació d'una nova matèria primera.
     * Si hi ha errors de validació, torna al formulari amb els missatges d'error.
     *
     * @param dto                les dades del formulari
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("materiaPrimera") MateriaPrimeraDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "materia-primera-form";
        }

        try {
            service.create(dto);
            String msg = messageSource.getMessage("flash.materiaprimera.created", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "materia-primera-form";
        }

        return "redirect:/web/materies-primeres";
    }

    /**
     * Mostra el formulari per editar una matèria primera existent.
     *
     * @param id                 l'identificador de la matèria primera
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "materia-primera-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("materiaPrimera", service.findById(id));
            model.addAttribute("accio", "Editar");
            return "materia-primera-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/materies-primeres";
        }
    }

    /**
     * Processa el formulari d'edició d'una matèria primera.
     * Si hi ha errors de validació, torna al formulari.
     *
     * @param id                 l'identificador
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("materiaPrimera") MateriaPrimeraDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "materia-primera-form";
        }

        try {
            service.update(id, dto);
            String msg = messageSource.getMessage("flash.materiaprimera.updated", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "materia-primera-form";
        }

        return "redirect:/web/materies-primeres";
    }

    /**
     * Elimina una matèria primera per id.
     * Captura tant {@link EntityNotFoundException} com {@link IllegalStateException}
     * (quan la matèria primera té lots associats) i redirigeix amb un missatge d'error comprensible.
     *
     * @param id                 l'identificador
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            MateriaPrimeraDTO dto = service.findById(id);
            service.delete(id);
            String msg = messageSource.getMessage("flash.materiaprimera.deleted", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/materies-primeres";
    }
}