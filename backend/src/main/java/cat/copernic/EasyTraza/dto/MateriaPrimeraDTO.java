package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades de matèria primera entre capes.
 * Evita exposar directament l'entitat del model a la capa de presentació.
 * Inclou validacions per garantir la integritat de les dades.
 */
public class MateriaPrimeraDTO {

    private Long id;

    /** Nom de la matèria primera. No pot estar buit ni superar 100 caràcters. */
    @NotBlank(message = "El nom és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String nom;

    /** Descripció opcional de la matèria primera. */
    @Size(max = 500, message = "La descripció no pot superar els 500 caràcters")
    private String descripcio;

    /**
     * Indica si aquesta matèria primera té lots associats.
     * S'utilitza a la vista per amagar el botó d'eliminar quan no es pot esborrar.
     */
    private boolean teLots;

    public MateriaPrimeraDTO() {}

    public MateriaPrimeraDTO(Long id, String nom, String descripcio) {
        this.id = id;
        this.nom = nom;
        this.descripcio = descripcio;
    }

    public Long getId()                  { return id; }
    public void setId(Long id)           { this.id = id; }

    public String getNom()               { return nom; }
    public void setNom(String nom)       { this.nom = nom; }

    public String getDescripcio()                    { return descripcio; }
    public void setDescripcio(String descripcio)     { this.descripcio = descripcio; }

    public boolean isTeLots()            { return teLots; }
    public void setTeLots(boolean v)     { this.teLots = v; }
}