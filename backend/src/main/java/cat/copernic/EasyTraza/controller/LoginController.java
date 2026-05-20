package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador que serveix la pàgina de login (RF25).
 * Spring Security gestiona el POST de /login automàticament;
 * aquest controlador només exposa el GET per renderitzar la vista.
 */
@Controller
public class LoginController {

    /**
     * Mostra la pàgina de login.
     * Els paràmetres d'error opcionals ({@code ?error}, {@code ?disabled},
     * {@code ?logout}, {@code ?expired}) els llegeix directament la vista Thymeleaf.
     *
     * @return la vista "login"
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}