package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO per a les línies d'un albarà de proveïdor. Cada línia identifica un lot,
 * la seva matèria primera i la quantitat rebuda.
 */
public class LiniaAlbaraProveidorDTO {

    private Long id;

    /**
     * Identificador del lot tal com apareix a l'embalatge.
     */
    @NotBlank(message = "{validation.lot.blank}")
    @Size(max = 100, message = "{validation.lot.size100}")
    private String idLot;

    /**
     * Identificador de la matèria primera associada al lot.
     */
    @NotNull(message = "{validation.materiaprimera.null}")
    private Long materiaPrimeraId;

    /**
     * Nom de la matèria primera (sols per a la vista).
     */
    private String materiaPrimeraNom;

    /**
     * Quantitat recepcionada. Ha de ser un valor positiu.
     */
    @NotNull(message = "{validation.quantitat.null}")
    @Positive(message = "{validation.quantitat.positive}")
    private Double quantitat;

    @NotBlank(message = "{validation.unitats.blank}")
    @Size(max = 20, message = "{validation.unitats.size20}")
    private String unitats;

    private LocalDate dataCaducitat;

    public LiniaAlbaraProveidorDTO() {
    }

    public LiniaAlbaraProveidorDTO(Long id, String idLot, Long materiaPrimeraId,
            String materiaPrimeraNom, Double quantitat, String unitats, LocalDate dataCaducitat) {
        this.id = id;
        this.idLot = idLot;
        this.materiaPrimeraId = materiaPrimeraId;
        this.materiaPrimeraNom = materiaPrimeraNom;
        this.quantitat = quantitat;
        this.unitats = unitats;
        this.dataCaducitat = dataCaducitat;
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

    public Long getMateriaPrimeraId() {
        return materiaPrimeraId;
    }

    public void setMateriaPrimeraId(Long materiaPrimeraId) {
        this.materiaPrimeraId = materiaPrimeraId;
    }

    public String getMateriaPrimeraNom() {
        return materiaPrimeraNom;
    }

    public void setMateriaPrimeraNom(String materiaPrimeraNom) {
        this.materiaPrimeraNom = materiaPrimeraNom;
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

    public LocalDate getDataCaducitat() {
        return dataCaducitat;
    }

    public void setDataCaducitat(LocalDate dataCaducitat) {
        this.dataCaducitat = dataCaducitat;
    }
}
