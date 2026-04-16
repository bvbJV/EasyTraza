package cat.copernic.EasyTraza.config;

/**
 * @author bharr
 */

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuració del codificador de contrasenyes.
 * Exposa un {@link PasswordEncoder} basat en BCrypt per complir amb el requisit RN63.
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Retorna un {@link BCryptPasswordEncoder} com a bean de Spring.
     * S'injecta al servei d'usuaris per hashjar les contrasenyes.
     *
     * @return el codificador BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
