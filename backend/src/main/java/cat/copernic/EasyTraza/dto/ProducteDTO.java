package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades de producte entre capes. Evita exposar directament
 * l'entitat del model a la capa de presentació. Inclou validacions per garantir
 * la integritat de les dades.
 */
public class ProducteDTO {

    private Long id;

    @NotBlank(message = "El nom és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String nom;

    /**
     * Descripció del producte. No pot superar 500 caràcters.
     */
    @Size(max = 500, message = "La descripció no pot superar els 500 caràcters")
    private String descripcio;

    private boolean teLinies;

    public ProducteDTO() {
    }

    public ProducteDTO(Long id, String nom, String descripcio) {
        this.id = id;
        this.nom = nom;
        this.descripcio = descripcio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public boolean isTeLinies() {
        return teLinies;
    }

    public void setTeLinies(boolean v) {
        this.teLinies = v;
    }
}
