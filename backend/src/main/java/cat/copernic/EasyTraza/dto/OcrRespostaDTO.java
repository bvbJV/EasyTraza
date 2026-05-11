package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import java.util.List;

/**
 * DTO de resposta del endpoint {@code POST /api/albara-proveidor/ocr}.
 *
 * <p>Conté les dades extretes per Google Gemini de la imatge d'un albarà de
 * proveïdor, enriquides amb la resolució de proveïdor i matèries primeres
 * contra la base de dades.</p>
 *
 * <p>Si {@link #proveidorNou} és {@code true}, el proveïdor no existeix a la BD
 * i l'usuari no podrà desar l'albarà fins que l'administrador el creï. El
 * mateix s'aplica a les línies amb {@link OcrLiniaRespostaDTO#isMateriaPrimeraNova()}.</p>
 *
 * @author bharr
 */
public class OcrRespostaDTO {

    /**
     * Data de recepció extreta en format ISO 8601 ({@code YYYY-MM-DD}).
     * Pot ser {@code null} si l'OCR no l'ha pogut identificar.
     */
    private String dataRecepcio;

    /**
     * Nom del proveïdor extret per l'OCR.
     * Pot ser {@code null}.
     */
    private String nomProveidor;

    /**
     * CIF del proveïdor extret per l'OCR (format {@code A12345678}).
     * Pot ser {@code null}.
     */
    private String cifProveidor;

    /**
     * Identificador del proveïdor resolt a la base de dades.
     * {@code null} si {@link #proveidorNou} és {@code true}.
     */
    private String proveidorId;

    /**
     * Indica si el proveïdor extret per l'OCR no existeix a la base de dades.
     * Si és {@code true}, el mòbil ha de mostrar un avís i bloquejar el desament
     * fins que l'administrador creï el proveïdor al web.
     */
    private boolean proveidorNou;

    /**
     * Llista de línies de lot extretes i enriquides.
     * Pot estar buida si l'OCR no ha identificat cap lot.
     */
    private List<OcrLiniaRespostaDTO> linies;

    /** Constructor per defecte requerit per Jackson. */
    public OcrRespostaDTO() {
    }

    /**
     * Constructor complet.
     *
     * @param dataRecepcio  data de recepció en format ISO 8601
     * @param nomProveidor  nom del proveïdor extret per OCR
     * @param cifProveidor  CIF del proveïdor extret per OCR
     * @param proveidorId   ID del proveïdor a la BD, o {@code null}
     * @param proveidorNou  {@code true} si el proveïdor no existeix a la BD
     * @param linies        llista de línies enriquides
     */
    public OcrRespostaDTO(String dataRecepcio, String nomProveidor, String cifProveidor,
                          String proveidorId, boolean proveidorNou,
                          List<OcrLiniaRespostaDTO> linies) {
        this.dataRecepcio = dataRecepcio;
        this.nomProveidor = nomProveidor;
        this.cifProveidor = cifProveidor;
        this.proveidorId = proveidorId;
        this.proveidorNou = proveidorNou;
        this.linies = linies;
    }

    /** @return data de recepció en format ISO 8601 */
    public String getDataRecepcio() { return dataRecepcio; }

    /** @param dataRecepcio data de recepció */
    public void setDataRecepcio(String dataRecepcio) { this.dataRecepcio = dataRecepcio; }

    /** @return nom del proveïdor extret per OCR */
    public String getNomProveidor() { return nomProveidor; }

    /** @param nomProveidor nom del proveïdor */
    public void setNomProveidor(String nomProveidor) { this.nomProveidor = nomProveidor; }

    /** @return CIF del proveïdor extret per OCR */
    public String getCifProveidor() { return cifProveidor; }

    /** @param cifProveidor CIF del proveïdor */
    public void setCifProveidor(String cifProveidor) { this.cifProveidor = cifProveidor; }

    /** @return ID del proveïdor a la BD, o {@code null} si no existeix */
    public String getProveidorId() { return proveidorId; }

    /** @param proveidorId ID del proveïdor */
    public void setProveidorId(String proveidorId) { this.proveidorId = proveidorId; }

    /** @return {@code true} si el proveïdor no existeix a la BD */
    public boolean isProveidorNou() { return proveidorNou; }

    /** @param proveidorNou {@code true} si és nou */
    public void setProveidorNou(boolean proveidorNou) { this.proveidorNou = proveidorNou; }

    /** @return llista de línies de lot enriquides */
    public List<OcrLiniaRespostaDTO> getLinies() { return linies; }

    /** @param linies llista de línies */
    public void setLinies(List<OcrLiniaRespostaDTO> linies) { this.linies = linies; }
}
