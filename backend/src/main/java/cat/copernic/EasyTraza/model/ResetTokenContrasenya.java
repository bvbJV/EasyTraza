package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entitat que representa un token de recuperació de contrasenya (RF26).
 * Cada token és un UUID únic associat a un email i té una caducitat de 30 minuts.
 * Un cop usat o caducat, s'elimina de la base de dades.
 */
@Entity
@Table(name = "reset_tokens_contrasenya")
public class ResetTokenContrasenya {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Token UUID únic generat per a la recuperació.
     */
    @Column(nullable = false, unique = true)
    private String token;

    /**
     * Email de l'usuari que ha sol·licitat la recuperació.
     */
    @Column(nullable = false)
    private String email;

    /**
     * Data i hora de caducitat del token (30 minuts des de la creació).
     */
    @Column(nullable = false)
    private LocalDateTime dataExpiracio;

    public ResetTokenContrasenya() {}

    public ResetTokenContrasenya(String token, String email, LocalDateTime dataExpiracio) {
        this.token = token;
        this.email = email;
        this.dataExpiracio = dataExpiracio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getDataExpiracio() { return dataExpiracio; }
    public void setDataExpiracio(LocalDateTime dataExpiracio) { this.dataExpiracio = dataExpiracio; }
}
