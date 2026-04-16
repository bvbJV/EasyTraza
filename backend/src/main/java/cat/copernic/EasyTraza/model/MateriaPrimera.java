package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */

import jakarta.persistence.*;

/**
 * Entitat que representa una matèria primera del sistema EasyTraza.
 * Una matèria primera és un producte base (farina, llevat, sucre, etc.)
 * que s'utilitza per a la fabricació de producte acabat.
 */
@Entity
@Table(name = "materies_primeres")
public class MateriaPrimera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

 
    @Column(nullable = false, unique = true)
    private String nom;


    @Column
    private String descripcio;

    public MateriaPrimera() {
    }

    public MateriaPrimera(Long id, String nom, String descripcio) {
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
}
