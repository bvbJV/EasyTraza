package cat.copernic.EasyTraza.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author bharr
 */
public class NIFValidator implements ConstraintValidator<ValidNIF, String> {

    private static final String LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final Pattern NIF_PATTERN = Pattern.compile("^(\\d{8})([A-Z])$");
    private static final Pattern NIE_PATTERN = Pattern.compile("^([XYZ])(\\d{7})([A-Z])$");

    @Override
    public boolean isValid(String nif, ConstraintValidatorContext context) {
        if (nif == null || nif.isBlank()) return true;
        String nifUpper = nif.toUpperCase();

        // NIE (X/Y/Z + 7 dígits + lletra)
        Matcher nieM = NIE_PATTERN.matcher(nifUpper);
        if (nieM.matches()) {
            return validateNIE(nieM, context);
        }

        // DNI (8 dígits + lletra)
        Matcher nifM = NIF_PATTERN.matcher(nifUpper);
        if (!nifM.matches()) {
            if (context != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "{validation.nif.format}").addConstraintViolation();
            }
            return false;
        }
        int numero = Integer.parseInt(nifM.group(1));
        char letraEsperada = LETRAS.charAt(numero % 23);
        if (nifM.group(2).charAt(0) != letraEsperada) {
            if (context != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "{validation.nif.control}").addConstraintViolation();
            }
            return false;
        }
        return true;
    }

    private boolean validateNIE(Matcher m, ConstraintValidatorContext context) {
        char inicial = m.group(1).charAt(0);
        int prefixNum = inicial == 'X' ? 0 : inicial == 'Y' ? 1 : 2;
        int numero = Integer.parseInt(String.valueOf(prefixNum) + m.group(2));
        char letraEsperada = LETRAS.charAt(numero % 23);
        if (m.group(3).charAt(0) != letraEsperada) {
            if (context != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "{validation.nif.control}").addConstraintViolation();
            }
            return false;
        }
        return true;
    }
}