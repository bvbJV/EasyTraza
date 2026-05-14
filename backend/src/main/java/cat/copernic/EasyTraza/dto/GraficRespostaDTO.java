package cat.copernic.EasyTraza.dto;

/**
 *
 * @author bharr
 */

import java.util.List;

/**
 * DTO de resposta per al gràfic mensual de productes (RF23).
 */
public class GraficRespostaDTO {

    /** Quantitat venuda per dia (índex 0 = dia 1). Mida = dies del mes. */
    private List<Double> dades;
    /** Total d'unitats venudes durant el mes. */
    private double total;
    /** Nom del producte o "Tots els productes". */
    private String etiqueta;

    public GraficRespostaDTO() {}

    public GraficRespostaDTO(List<Double> dades, double total, String etiqueta) {
        this.dades    = dades;
        this.total    = total;
        this.etiqueta = etiqueta;
    }

    public List<Double> getDades()             { return dades; }
    public void setDades(List<Double> dades)   { this.dades = dades; }
    public double getTotal()                   { return total; }
    public void setTotal(double total)         { this.total = total; }
    public String getEtiqueta()                { return etiqueta; }
    public void setEtiqueta(String etiqueta)   { this.etiqueta = etiqueta; }
}