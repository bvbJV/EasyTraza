package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.validation.ValidNIFoCIF;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades de proveïdor entre capes.
 * Evita exposar directament l'entitat del model a la capa de presentació.
 * Inclou validacions per garantir la integritat de les dades.
 */
public class ProveidorDTO {


    /** CIF del proveïdor. Ha de començar per lletra i tenir exactament 9 caràcters. És únic. */
    @NotBlank(message = "El CIF és obligatori")
    @ValidNIFoCIF(message = "CIF o NIF no vàlid")  // cuando lo necesites
    private String cif;

    /** Nom del proveïdor. No pot estar buit ni superar 150 caràcters. */
    @NotBlank(message = "El nom és obligatori")
    @Size(max = 150, message = "El nom no pot superar els 150 caràcters")
    private String nom;

    /** Adreça del proveïdor. Obligatòria. */
    @NotBlank(message = "L'adreça és obligatòria")
    @Size(max = 300, message = "L'adreça no pot superar els 300 caràcters")
    private String adreca;

    /** Registre sanitari del proveïdor. Obligatori. */
    @NotBlank(message = "El registre sanitari és obligatori")
    @Size(max = 100, message = "El registre sanitari no pot superar els 100 caràcters")
    private String registreSanitari;
    
    private boolean teAlbarans;

    public ProveidorDTO() {
    }

    public ProveidorDTO(String cif, String nom, String adreca, String registreSanitari) {
        this.cif = cif;
        this.nom = nom;
        this.adreca = adreca;
        this.registreSanitari = registreSanitari;
    }

    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getRegistreSanitari() { return registreSanitari; }
    public void setRegistreSanitari(String registreSanitari) { this.registreSanitari = registreSanitari; }
    
    public boolean isTeAlbarans()          { return teAlbarans; }
    public void setTeAlbarans(boolean v)   { this.teAlbarans = v; }
}