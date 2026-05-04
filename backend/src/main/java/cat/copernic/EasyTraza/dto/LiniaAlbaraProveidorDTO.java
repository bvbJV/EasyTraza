package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.validation.MateriaPrimeraOmplerta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO per a les línies d'un albarà de proveïdor. Cada línia identifica un lot,
 * la seva matèria primera i la quantitat rebuda.
 */
@MateriaPrimeraOmplerta
public class LiniaAlbaraProveidorDTO {

    private Long id;

    /**
     * Identificador del lot tal com apareix a l'embalatge.
     */
    @NotBlank(message = "L'identificador del lot és obligatori")
    @Size(max = 100, message = "L'identificador del lot no pot superar els 100 caràcters")
    private String idLot;

    /**
     * Identificador de la matèria primera associada al lot.
     */
    private Long materiaPrimeraId;

    /**
     * Nom de la matèria primera nova (quan no existeix a la BD, per crear-la al
     * desar).
     */
    private String nomMateriaPrimeraNova;

    /**
     * Nom de la matèria primera (sols per a la vista).
     */
    private String materiaPrimeraNom;

    /**
     * Quantitat recepcionada. Ha de ser un valor positiu.
     */
    @NotNull(message = "La quantitat és obligatòria")
    @Positive(message = "La quantitat ha de ser superior a zero")
    private Double quantitat;

    public LiniaAlbaraProveidorDTO() {
    }

    public LiniaAlbaraProveidorDTO(Long id, String idLot, Long materiaPrimeraId,
            String materiaPrimeraNom, Double quantitat) {
        this.id = id;
        this.idLot = idLot;
        this.materiaPrimeraId = materiaPrimeraId;
        this.materiaPrimeraNom = materiaPrimeraNom;
        this.quantitat = quantitat;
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

    public String getNomMateriaPrimeraNova() {
        return nomMateriaPrimeraNova;
    }

    public void setNomMateriaPrimeraNova(String nomMateriaPrimeraNova) {
        this.nomMateriaPrimeraNova = nomMateriaPrimeraNova;
    }
}
