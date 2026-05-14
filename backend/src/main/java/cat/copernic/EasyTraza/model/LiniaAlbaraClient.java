package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */

import jakarta.persistence.*;

/**
 * Entitat que representa una línia de producció d'un albarà de client.
 * Cada línia conté el producte lliurat, l'operari que l'ha produït i la
 * quantitat. Una línia inclosa a un albarà lliurat no es pot modificar.
 */
@Entity
@Table(name = "linies_albara_client")
public class LiniaAlbaraClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Producte fabricat i lliurat en aquesta línia. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producte_id", nullable = false)
    private Producte producte;

    /** Operari que ha creat aquesta línia de producció. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operari_id", nullable = false)
    private Usuari operari;

    /** Quantitat de producte lliurat. Ha de ser major que zero. */
    @Column(nullable = false)
    private Double quantitat;

    /** Albarà de client al qual pertany aquesta línia. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "albara_client_id", nullable = false)
    private AlbaraClient albaraClient;

    /** Constructor per defecte requerit per JPA. */
    public LiniaAlbaraClient() {
    }

    /**
     * Constructor complet.
     *
     * @param id           identificador generat per la BD
     * @param producte     producte d'aquesta línia
     * @param operari      operari que crea la línia
     * @param quantitat    quantitat lliurada
     * @param albaraClient albarà al qual pertany
     */
    public LiniaAlbaraClient(Long id, Producte producte, Usuari operari,
                              Double quantitat, AlbaraClient albaraClient) {
        this.id           = id;
        this.producte     = producte;
        this.operari      = operari;
        this.quantitat    = quantitat;
        this.albaraClient = albaraClient;
    }

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public Producte getProducte()              { return producte; }
    public void setProducte(Producte p)        { this.producte = p; }
    public Usuari getOperari()                 { return operari; }
    public void setOperari(Usuari u)           { this.operari = u; }
    public Double getQuantitat()               { return quantitat; }
    public void setQuantitat(Double q)         { this.quantitat = q; }
    public AlbaraClient getAlbaraClient()      { return albaraClient; }
    public void setAlbaraClient(AlbaraClient a){ this.albaraClient = a; }
}
