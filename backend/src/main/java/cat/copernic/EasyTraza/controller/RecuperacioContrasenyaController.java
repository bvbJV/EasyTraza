package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.service.RecuperacioContrasenyaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador per al flux de recuperació de contrasenya (RF26).
 *
 * <ul>
 *   <li>GET  /recuperar-contrasenya → formulari per entrar l'email</li>
 *   <li>POST /recuperar-contrasenya → processa l'email i envia el correu</li>
 *   <li>GET  /nova-contrasenya      → formulari per entrar la nova contrasenya</li>
 *   <li>POST /nova-contrasenya      → desa la nova contrasenya</li>
 * </ul>
 */
@Controller
public class RecuperacioContrasenyaController {

    private final RecuperacioContrasenyaService recuperacioService;

    /**
     * Constructor amb injecció del servei de recuperació.
     *
     * @param recuperacioService servei que gestiona el flux RF26
     */
    public RecuperacioContrasenyaController(RecuperacioContrasenyaService recuperacioService) {
        this.recuperacioService = recuperacioService;
    }

    /**
     * Mostra el formulari per introduir l'email de recuperació.
     *
     * @return la vista recuperar-contrasenya
     */
    @GetMapping("/recuperar-contrasenya")
    public String mostrarFormulariRecuperacio() {
        return "recuperar-contrasenya";
    }

    /**
     * Processa la sol·licitud de recuperació. Sempre mostra el missatge d'èxit
     * independentment de si l'email existeix, per no revelar informació.
     *
     * @param email l'email introduït per l'usuari
     * @return redirecció amb paràmetre ?enviat per mostrar el missatge
     */
    @PostMapping("/recuperar-contrasenya")
    public String processarRecuperacio(@RequestParam String email) {
        recuperacioService.processarSolicitudRecuperacio(email);
        return "redirect:/recuperar-contrasenya?enviat";
    }

    /**
     * Mostra el formulari per introduir la nova contrasenya.
     * Si el token no és vàlid o ha caducat, redirigeix amb error.
     *
     * @param token el token UUID de l'email
     * @param model el model de la vista
     * @return la vista nova-contrasenya o redirecció si el token no és vàlid
     */
    @GetMapping("/nova-contrasenya")
    public String mostrarFormulariNovaContrasenya(@RequestParam String token, Model model) {
        if (!recuperacioService.esTokenValid(token)) {
            return "redirect:/recuperar-contrasenya?tokenInvalid";
        }
        model.addAttribute("token", token);
        return "nova-contrasenya";
    }

    /**
     * Processa la nova contrasenya. Valida longitud mínima i que el token segueixi sent vàlid.
     *
     * @param token           el token UUID
     * @param novaContrasenya la nova contrasenya introduïda
     * @param confirmar       la confirmació de la nova contrasenya
     * @param model           el model de la vista
     * @return redirecció al login amb ?contrasenyaCanviada o torna al formulari amb error
     */
    @PostMapping("/nova-contrasenya")
    public String processarNovaContrasenya(@RequestParam String token,
                                           @RequestParam String novaContrasenya,
                                           @RequestParam String confirmar,
                                           Model model) {
        if (!recuperacioService.esTokenValid(token)) {
            return "redirect:/recuperar-contrasenya?tokenInvalid";
        }
        if (novaContrasenya.length() < 8) {
            model.addAttribute("token", token);
            model.addAttribute("error", "La contrasenya ha de tenir mínim 8 caràcters.");
            return "nova-contrasenya";
        }
        if (!novaContrasenya.equals(confirmar)) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Les contrasenyes no coincideixen.");
            return "nova-contrasenya";
        }
        recuperacioService.actualitzarContrasenya(token, novaContrasenya);
        return "redirect:/login?contrasenyaCanviada";
    }
}
