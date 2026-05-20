package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.model.Usuari;
import cat.copernic.EasyTraza.security.UsuariPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Interceptor global que injecta l'usuari autenticat al model de totes les vistes.
 * <p>
 * Gràcies a aquest advice, els fragments Thymeleaf (especialment el sidebar)
 * poden accedir a {@code usuariActual} sense que cap controlador ho gestioni
 * explícitament. Evita repetir codi a tots els controladors.
 * </p>
 * <p>
 * Usos a les plantilles:
 * <ul>
 *   <li>{@code ${usuariActual.nom}} — nom de l'usuari loguejat</li>
 *   <li>{@code ${usuariActual.esAdmin}} — true si és administrador</li>
 * </ul>
 * </p>
 */
@ControllerAdvice
public class UsuariModelAdvice {

    /**
     * Afegeix l'entitat {@link Usuari} de l'usuari autenticat al model amb la clau
     * {@code usuariActual}. Si no hi ha sessió activa, no s'afegeix res.
     *
     * @param model el model Thymeleaf de la petició actual
     * @param auth  l'autenticació de Spring Security (pot ser null si no hi ha sessió)
     */
    @ModelAttribute
    public void addCurrentUser(Model model, Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuariPrincipal principal) {
            model.addAttribute("usuariActual", principal.getUsuari());
        }
    }
}