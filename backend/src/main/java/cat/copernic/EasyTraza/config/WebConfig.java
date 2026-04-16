package cat.copernic.EasyTraza.config;

/**
 * @author bharr
 */

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuració MVC per servir els fitxers pujats pels usuaris (avatars).
 * Els fitxers es guarden al directori configurat via {@code app.upload.dir}
 * i s'exposen sota la URL {@code /uploads/**}.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Registra el gestor de recursos estàtics per als fitxers pujats.
     *
     * @param registry el registre de resource handlers de Spring MVC
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}
