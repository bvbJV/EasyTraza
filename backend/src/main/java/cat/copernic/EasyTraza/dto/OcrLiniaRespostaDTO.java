package cat.copernic.EasyTraza.dto;

/**
 * DTO de resposta per a cada línia de lot extreta per l'OCR d'un albarà de proveïdor.
 * Retornat pel endpoint {@code POST /api/albara-proveidor/ocr} al client mòbil.
 *
 * <p>Els camps {@code materiaPrimeraId} i {@code materiaPrimeraNova} indiquen si la
 * matèria primera ha estat reconeguda a la base de dades o si cal crear-la manualment.</p>
 *
 * @author bharr
 */
public class OcrLiniaRespostaDTO {

    /**
     * Identificador del lot tal com apareix a l'embalatge o al document.
     * Pot ser {@code null} si l'OCR no l'ha pogut llegir.
     */
    private String idLot;

    /**
     * Nom de la matèria primera tal com l'ha extret l'OCR.
     * Pot ser {@code null} si no s'ha pogut identificar.
     */
    private String nomMateriaPrimera;

    /**
     * Quantitat recepcionada extreta pel OCR.
     * Pot ser {@code null} si no s'ha pogut llegir.
     */
    private Double quantitat;

    /**
     * Unitats de la quantitat (ex: "kg", "L", "u").
     * Pot ser {@code null} si no s'ha pogut llegir.
     */
    private String unitats;

    /**
     * Identificador de la matèria primera resolta a la base de dades.
     * {@code null} si {@link #materiaPrimeraNova} és {@code true}.
     */
    private Long materiaPrimeraId;

    /**
     * Indica si la matèria primera extreta per l'OCR no existeix a la base de dades.
     * Si és {@code true}, el mòbil ha de mostrar un avís a l'usuari i no podrà
     * desar l'albarà fins que la matèria primera sigui creada per l'administrador.
     */
    private boolean materiaPrimeraNova;

    /** Constructor per defecte requerit per Jackson. */
    public OcrLiniaRespostaDTO() {
    }

    /**
     * Constructor complet.
     *
     * @param idLot              identificador del lot
     * @param nomMateriaPrimera  nom de la matèria primera extret per OCR
     * @param quantitat          quantitat extreta
     * @param unitats            unitats extreta
     * @param materiaPrimeraId   ID de la matèria primera a la BD, o {@code null}
     * @param materiaPrimeraNova {@code true} si la matèria primera no existeix a la BD
     */
    public OcrLiniaRespostaDTO(String idLot, String nomMateriaPrimera, Double quantitat,
                               String unitats, Long materiaPrimeraId, boolean materiaPrimeraNova) {
        this.idLot = idLot;
        this.nomMateriaPrimera = nomMateriaPrimera;
        this.quantitat = quantitat;
        this.unitats = unitats;
        this.materiaPrimeraId = materiaPrimeraId;
        this.materiaPrimeraNova = materiaPrimeraNova;
    }

    /** @return identificador del lot */
    public String getIdLot() { return idLot; }

    /** @param idLot identificador del lot */
    public void setIdLot(String idLot) { this.idLot = idLot; }

    /** @return nom de la matèria primera extret per OCR */
    public String getNomMateriaPrimera() { return nomMateriaPrimera; }

    /** @param nomMateriaPrimera nom de la matèria primera */
    public void setNomMateriaPrimera(String nomMateriaPrimera) {
        this.nomMateriaPrimera = nomMateriaPrimera;
    }

    /** @return quantitat extreta */
    public Double getQuantitat() { return quantitat; }

    /** @param quantitat quantitat extreta */
    public void setQuantitat(Double quantitat) { this.quantitat = quantitat; }

    /** @return unitats extreta */
    public String getUnitats() { return unitats; }

    /** @param unitats unitats extreta */
    public void setUnitats(String unitats) { this.unitats = unitats; }

    /** @return ID de la matèria primera a la BD, o {@code null} si no existeix */
    public Long getMateriaPrimeraId() { return materiaPrimeraId; }

    /** @param materiaPrimeraId ID de la matèria primera */
    public void setMateriaPrimeraId(Long materiaPrimeraId) {
        this.materiaPrimeraId = materiaPrimeraId;
    }

    /** @return {@code true} si la matèria primera no existeix a la BD */
    public boolean isMateriaPrimeraNova() { return materiaPrimeraNova; }

    /** @param materiaPrimeraNova {@code true} si és nova */
    public void setMateriaPrimeraNova(boolean materiaPrimeraNova) {
        this.materiaPrimeraNova = materiaPrimeraNova;
    }
}