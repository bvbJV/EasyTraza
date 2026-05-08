package cat.copernic.EasyTraza.enums;

/**
 *
 * @author bharr
 */

/**
 * Enumeració que representa els possibles estats d'un lot de matèria primera.
 */
public enum EstatLot {
    /** El lot s'ha rebut però encara no s'ha utilitzat en producció. */
    EN_ESTOC,
    /** El lot s'està fent servir activament per a la producció. */
    OBERT,
    /** El lot s'ha consumit completament. */
    ACABAT
}
