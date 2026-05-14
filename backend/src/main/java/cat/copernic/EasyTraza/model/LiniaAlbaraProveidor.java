package cat.copernic.EasyTraza.model;

/**
 * @author bharr
 */
import jakarta.persistence.*;

/**
 * Entitat que representa una línia d'un albarà de proveïdor. Cada línia conté
 * l'identificador del lot rebut, la matèria primera associada i la quantitat
 * recepcionada.
 */
@Entity
@Table(name = "linies_albara_proveidor")
public class LiniaAlbaraProveidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Identificador del lot tal com apareix a l'embalatge del proveïdor.
     */
    @Column(name = "id_lot", nullable = false)
    private String idLot;

    /**
     * Matèria primera a la qual pertany aquest lot.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_primera_id", nullable = false)
    private MateriaPrimera materiaPrimera;

    /**
     * Quantitat recepcionada en les unitats pròpies de la matèria primera.
     */
    @Column(nullable = false)
    private Double quantitat;

    @Column(nullable = false)
    private String unitats;

    /**
     * Albarà al qual pertany aquesta línia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "albara_proveidor_id", nullable = false)
    private AlbaraProveidor albaraProveidor;

    /**
     * Lot de la BD corresponent a aquesta línia. Permet que múltiples albarans
     * comparteixin el mateix registre de lot sense duplicar-lo.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    public LiniaAlbaraProveidor() {
    }

    public LiniaAlbaraProveidor(Long id, String idLot, MateriaPrimera materiaPrimera,
            Double quantitat, String unitats, AlbaraProveidor albaraProveidor, Lot lot) {
        this.id = id;
        this.idLot = idLot;
        this.materiaPrimera = materiaPrimera;
        this.quantitat = quantitat;
        this.unitats = unitats;
        this.albaraProveidor = albaraProveidor;
        this.lot = lot;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdLot() {
        return idLot;
    }

    public void setIdLot(String idLot) {
        this.idLot = idLot;
    }

    public MateriaPrimera getMateriaPrimera() {
        return materiaPrimera;
    }

    public void setMateriaPrimera(MateriaPrimera materiaPrimera) {
        this.materiaPrimera = materiaPrimera;
    }

    public Double getQuantitat() {
        return quantitat;
    }

    public void setQuantitat(Double quantitat) {
        this.quantitat = quantitat;
    }

    public String getUnitats() {
        return unitats;
    }

    public void setUnitats(String unitats) {
        this.unitats = unitats;
    }

    public AlbaraProveidor getAlbaraProveidor() {
        return albaraProveidor;
    }

    public void setAlbaraProveidor(AlbaraProveidor albaraProveidor) {
        this.albaraProveidor = albaraProveidor;
    }

    public Lot getLot() {
        return lot;
    }

    public void setLot(Lot lot) {
        this.lot = lot;
    }
}
