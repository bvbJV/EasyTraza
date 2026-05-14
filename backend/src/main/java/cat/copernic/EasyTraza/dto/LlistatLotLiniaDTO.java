package cat.copernic.EasyTraza.dto;

/**
 *
 * @author bharr
 */

import java.time.LocalDateTime;

/**
 * DTO que representa una línia del llistat de traçabilitat per lot (RF20).
 * Cada instància correspon a una línia de producció d'un albarà de client
 * associat al lot consultat.
 */
public class LlistatLotLiniaDTO {

    /** Nom del producte fabricat i lliurat. */
    private String producteNom;

    /** Quantitat fabricada i lliurada d'aquest producte. */
    private Double quantitat;

    /** Nom complet del client que ha rebut el producte. */
    private String clientNom;

    /** Identificador únic de l'albarà de client. */
    private Long numeroAlbara;

    /** Data i hora del lliurament de l'albarà. */
    private LocalDateTime dataAlbara;

    /** Constructor per defecte. */
    public LlistatLotLiniaDTO() {}

    /**
     * Constructor complet.
     *
     * @param producteNom  nom del producte fabricat
     * @param quantitat    quantitat lliurada
     * @param clientNom    nom complet del client
     * @param numeroAlbara identificador de l'albarà
     * @param dataAlbara   data i hora del lliurament
     */
    public LlistatLotLiniaDTO(String producteNom, Double quantitat,
                               String clientNom, Long numeroAlbara,
                               LocalDateTime dataAlbara) {
        this.producteNom  = producteNom;
        this.quantitat    = quantitat;
        this.clientNom    = clientNom;
        this.numeroAlbara = numeroAlbara;
        this.dataAlbara   = dataAlbara;
    }

    public String getProducteNom()            { return producteNom; }
    public void setProducteNom(String p)      { this.producteNom = p; }
    public Double getQuantitat()              { return quantitat; }
    public void setQuantitat(Double q)        { this.quantitat = q; }
    public String getClientNom()              { return clientNom; }
    public void setClientNom(String c)        { this.clientNom = c; }
    public Long getNumeroAlbara()             { return numeroAlbara; }
    public void setNumeroAlbara(Long n)       { this.numeroAlbara = n; }
    public LocalDateTime getDataAlbara()      { return dataAlbara; }
    public void setDataAlbara(LocalDateTime d){ this.dataAlbara = d; }
}
