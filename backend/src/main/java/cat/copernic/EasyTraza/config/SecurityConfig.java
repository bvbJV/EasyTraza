package cat.copernic.EasyTraza.config;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.service.UsuariUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Configuració de seguretat de l'aplicació.
 * <p>
 * Gestiona l'autenticació web via formulari (RF25), la protecció de rutes per
 * rol i el tancament de sessió (RF28). L'API REST (/api/**) resta oberta per al
 * client mòbil, que gestiona la seva pròpia identificació (RF29).
 * </p>
 * <ul>
 * <li>Rutes públiques: /login, recursos estàtics, /api/**</li>
 * <li>Rutes admin (ROLE_ADMIN): usuaris, productes, proveïdors, matèries
 * primeres, clients</li>
 * <li>Rutes autenticades (ROLE_ADMIN + ROLE_USER): la resta de /web/**</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UsuariUserDetailsService userDetailsService;

    /**
     * Constructor amb injecció del servei d'autenticació.
     *
     * @param userDetailsService servei que carrega usuaris per email
     */
    public SecurityConfig(UsuariUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /**
     * Configura la cadena de filtres de seguretat.
     * <p>
     * CSRF desactivat: els formularis de la UI ja estan protegits per sessió i
     * login, i l'API REST mòbil no suporta tokens CSRF. Es pot activar en una
     * fase futura afegint el token CSRF als formularis JS dinàmics (modals de
     * confirmació).
     * </p>
     *
     * @param http el builder de configuració de seguretat HTTP
     * @return la cadena de filtres configurada
     * @throws Exception si hi ha algun error de configuració
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
                )
                .userDetailsService(userDetailsService)
                .authorizeHttpRequests(auth -> auth
                // ── Recursos públics i login ──────────────────────────────
                .requestMatchers("/login", "/recuperar-contrasenya", "/nova-contrasenya",
                        "/css/**", "/js/**", "/uploads/**").permitAll()
                // ── API REST mòbil: sense autenticació web (RF29) ─────────
                .requestMatchers("/api/**").permitAll()
                // ── Només ADMIN ──────────────────────────────────────────
                .requestMatchers(
                        "/web/usuaris/**",
                        "/web/productes/**",
                        "/web/proveidors/**",
                        "/web/materies-primeres/**",
                        "/web/clients/**"
                ).hasRole("ADMIN")
                // ── Qualsevol usuari autenticat (ADMIN + USER) ────────────
                .anyRequest().authenticated()
                )
                // ── Formulari de login (RF25) ─────────────────────────────────
                .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/web/albara-client", true)
                .failureUrl("/login?error")
                .permitAll()
                )
                // ── Logout (RF28) ─────────────────────────────────────────────
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
                )
                // ── Gestió de sessions (RN65) ─────────────────────────────────
                .sessionManagement(session -> session
                .invalidSessionUrl("/login?expired")
                .maximumSessions(1) // evita sessions concurrent
                .expiredUrl("/login?expired") // si la sessió es sobreescriu
                        
                );
        
        

        return http.build();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

}
