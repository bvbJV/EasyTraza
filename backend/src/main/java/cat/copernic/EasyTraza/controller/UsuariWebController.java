package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.service.UsuariService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador web (Thymeleaf) per a la gestió d'usuaris.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/usuaris.
 */
@Controller
@RequestMapping("/web/usuaris")
public class UsuariWebController {

    private final UsuariService service;
    private static final Logger log = LoggerFactory.getLogger(UsuariWebController.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param service el servei d'usuaris
     */
    public UsuariWebController(UsuariService service) {
        this.service = service;
    }

    /**
     * Mostra el llistat complet d'usuaris.
     *
     * @param model el model Thymeleaf
     * @return la vista "usuari-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat d'usuaris");
        model.addAttribute("usuaris", service.findAll());
        return "usuari-list";
    }

    /**
     * Mostra el formulari per crear un nou usuari.
     *
     * @param model el model Thymeleaf
     * @return la vista "usuari-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        UsuariDTO dto = new UsuariDTO();
        dto.setAutenticacioActiva(true);
        model.addAttribute("usuari", dto);
        model.addAttribute("accio", "Crear");
        return "usuari-form";
    }

    /**
     * Processa el formulari de creació d'un nou usuari.
     * Valida que la contrasenya no sigui buida en creació.
     *
     * @param dto                les dades del formulari
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("usuari") UsuariDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validació manual: contrasenya obligatòria en creació
        if (!StringUtils.hasText(dto.getContrasenya())) {
            bindingResult.rejectValue("contrasenya", "NotBlank",
                    "La contrasenya és obligatòria en crear un usuari");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "usuari-form";
        }

        try {
            service.create(dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' creat correctament.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "usuari-form";
        }

        return "redirect:/web/usuaris";
    }

    /**
     * Mostra el formulari per editar un usuari existent.
     * La contrasenya no es pre-omple per seguretat.
     *
     * @param id                 l'identificador de l'usuari
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "usuari-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("usuari", service.findById(id));
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/usuaris";
        }
    }

    /**
     * Processa el formulari d'edició d'un usuari.
     * Si la contrasenya es deixa en blanc, es conserva l'existent.
     *
     * @param id                 l'identificador de l'usuari
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("usuari") UsuariDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        }

        try {
            service.update(id, dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' actualitzat correctament.");
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        }

        return "redirect:/web/usuaris";
    }

    /**
     * Elimina un usuari per id.
     *
     * @param id                 l'identificador de l'usuari
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            UsuariDTO dto = service.findById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' eliminat correctament.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/usuaris";
    }

    /**
     * Activa o desactiva l'autenticació d'un usuari (RF29).
     * Accessible des del llistat com a acció ràpida.
     *
     * @param id                 l'identificador de l'usuari
     * @param activa             true per activar, false per desactivar
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/autenticacio")
    public String toggleAutenticacio(@PathVariable Long id,
                                     @RequestParam boolean activa,
                                     RedirectAttributes redirectAttributes) {
        try {
            UsuariDTO dto = service.findById(id);
            service.toggleAutenticacio(id, activa);
            String estat = activa ? "activada" : "desactivada";
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Autenticació " + estat + " per a l'usuari '" + dto.getNom() + " " + dto.getCognoms() + "'.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/usuaris";
    }
}