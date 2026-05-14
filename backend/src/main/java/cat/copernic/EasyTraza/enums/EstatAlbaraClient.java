package cat.copernic.EasyTraza.enums;

/**
 *
 * @author bharr
 */
/**
 * Estats possibles d'un albarà de client.
 * <ul>
 * <li>{@link #PENDENT} — creat però encara no lliurat al client.</li>
 * <li>{@link #LLIURAT} — lliurat al client; no es pot modificar ni
 * eliminar.</li>
 * </ul>
 */
public enum EstatAlbaraClient {
    PENDENT,
    LLIURAT
}
