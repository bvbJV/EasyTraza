package cat.copernic.EasyTraza.dto;

/**
 *
 * @author bharr
 */

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO per a les línies d'un albarà de client. Cada línia identifica el
 * producte, l'operari i la quantitat lliurada.
 */
public class LiniaAlbaraClientDTO {

    private Long id;

    /** Identificador del producte. Obligatori. */
    @NotNull(message = "{validation.liniaalbaraclient.producte.null}")
    private Long producteId;

    /** Nom del producte (sols per a la vista). */
    private String producteNom;

    /** Identificador de l'operari. Obligatori. */
    @NotNull(message = "{validation.liniaalbaraclient.operari.null}")
    private Long operariId;

    /** Nom complet de l'operari (sols per a la vista). */
    private String operariNom;

    /** Quantitat lliurada. Ha de ser positiva. */
    @NotNull(message = "{validation.quantitat.null}")
    @Positive(message = "{validation.quantitat.positive}")
    private Double quantitat;

    public LiniaAlbaraClientDTO() {
    }

    /**
     * Constructor complet.
     *
     * @param id          identificador de la línia
     * @param producteId  id del producte
     * @param producteNom nom del producte
     * @param operariId   id de l'operari
     * @param operariNom  nom de l'operari
     * @param quantitat   quantitat lliurada
     */
    public LiniaAlbaraClientDTO(Long id, Long producteId, String producteNom,
                                 Long operariId, String operariNom, Double quantitat) {
        this.id          = id;
        this.producteId  = producteId;
        this.producteNom = producteNom;
        this.operariId   = operariId;
        this.operariNom  = operariNom;
        this.quantitat   = quantitat;
    }

    public Long getId()               { return id; }
    public void setId(Long id)        { this.id = id; }
    public Long getProducteId()       { return producteId; }
    public void setProducteId(Long p) { this.producteId = p; }
    public String getProducteNom()    { return producteNom; }
    public void setProducteNom(String n) { this.producteNom = n; }
    public Long getOperariId()        { return operariId; }
    public void setOperariId(Long o)  { this.operariId = o; }
    public String getOperariNom()     { return operariNom; }
    public void setOperariNom(String n) { this.operariNom = n; }
    public Double getQuantitat()      { return quantitat; }
    public void setQuantitat(Double q){ this.quantitat = q; }
}
