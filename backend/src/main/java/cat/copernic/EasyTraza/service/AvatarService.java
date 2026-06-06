package cat.copernic.EasyTraza.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * Servei auxiliar per gestionar la pujada de fitxers d'avatar al disc.
 */
@Component
public class AvatarService {

    private static final List<String> EXTENSIONS_PERMESES =
            List.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Valida i desa un fitxer d'avatar al disc.
     *
     * @param fitxer el MultipartFile pujat
     * @return la ruta relativa accessible via HTTP (ex: /uploads/avatars/uuid.jpg)
     * @throws IOException si no es pot escriure al disc
     * @throws IllegalArgumentException si el tipus de fitxer no és vàlid
     */
    public String desarAvatar(MultipartFile fitxer) throws IOException {
        String ext = StringUtils.getFilenameExtension(fitxer.getOriginalFilename());
        if (ext == null || ext.isBlank()) {
            ext = "jpg"; // extensió per defecte
        }
        if (!EXTENSIONS_PERMESES.contains(ext.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Tipus de fitxer no permès. Formats acceptats: JPG, PNG, GIF, WEBP.");
        }
        String nomFitxer = UUID.randomUUID() + "." + ext.toLowerCase();
        Path dest = Paths.get(uploadDir, "avatars", nomFitxer);
        Files.createDirectories(dest.getParent());
        fitxer.transferTo(dest);
        return "/uploads/avatars/" + nomFitxer;
    }
}