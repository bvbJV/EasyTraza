package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */

import jakarta.persistence.*;

/**
 * Entitat que representa un document (imatge o PDF) associat
 * a un albarà de proveïdor. L'enunciat exigeix guardar-ne un o més a la BD.
 */
@Entity
@Table(name = "documents_albara_proveidor")
public class DocumentAlbara {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom original del fitxer (p.ex. "albara_001.jpg"). */
    @Column(nullable = false)
    private String nomFitxer;

    /** Tipus MIME del fitxer (p.ex. "image/jpeg", "application/pdf"). */
    @Column(nullable = false)
    private String tipusMime;

    /** Contingut binari del fitxer emmagatzemat a la BD. */
    @Column(name = "contingut", columnDefinition = "LONGBLOB")
    private byte[] contingut;

    /** Albarà al qual pertany aquest document. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "albara_proveidor_id", nullable = false)
    private AlbaraProveidor albaraProveidor;

    public DocumentAlbara() {}

    public DocumentAlbara(String nomFitxer, String tipusMime,
                           byte[] contingut, AlbaraProveidor albaraProveidor) {
        this.nomFitxer = nomFitxer;
        this.tipusMime = tipusMime;
        this.contingut = contingut;
        this.albaraProveidor = albaraProveidor;
    }

    // getters i setters de tots els camps
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomFitxer() { return nomFitxer; }
    public void setNomFitxer(String nomFitxer) { this.nomFitxer = nomFitxer; }
    public String getTipusMime() { return tipusMime; }
    public void setTipusMime(String tipusMime) { this.tipusMime = tipusMime; }
    public byte[] getContingut() { return contingut; }
    public void setContingut(byte[] contingut) { this.contingut = contingut; }
    public AlbaraProveidor getAlbaraProveidor() { return albaraProveidor; }
    public void setAlbaraProveidor(AlbaraProveidor a) { this.albaraProveidor = a; }
}
