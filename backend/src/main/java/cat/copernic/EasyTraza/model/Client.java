package cat.copernic.EasyTraza.model;

/**
 * @author [bharr]
 */
import jakarta.persistence.*;

/**
 * Entitat que representa un client del sistema EasyTraza.
 * Un client és l'entitat física o jurídica a qui es lliura producte.
 * S'identifica pel seu NIF, que actua com a clau primària.
 */
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @Column(nullable = false, unique = true, length = 9)
    private String nif;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(nullable = false, length = 150)
    private String cognoms;

    @Column(length = 300)
    private String adreca;

    @Column(length = 20)
    private String telefon;

    @Column(length = 200)
    private String correuElectronic;

    @Column(name = "registre_sanitari", length = 100)
    private String registreSanitari;

    @Column(length = 500)
    private String observacions;

    public Client() {
    }

    public Client(String nif, String nom, String cognoms, String adreca,
                  String telefon, String correuElectronic,
                  String registreSanitari, String observacions) {
        this.nif = nif;
        this.nom = nom;
        this.cognoms = cognoms;
        this.adreca = adreca;
        this.telefon = telefon;
        this.correuElectronic = correuElectronic;
        this.registreSanitari = registreSanitari;
        this.observacions = observacions;
    }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognoms() { return cognoms; }
    public void setCognoms(String cognoms) { this.cognoms = cognoms; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getCorreuElectronic() { return correuElectronic; }
    public void setCorreuElectronic(String correuElectronic) { this.correuElectronic = correuElectronic; }

    public String getRegistreSanitari() { return registreSanitari; }
    public void setRegistreSanitari(String registreSanitari) { this.registreSanitari = registreSanitari; }

    public String getObservacions() { return observacions; }
    public void setObservacions(String observacions) { this.observacions = observacions; }
}