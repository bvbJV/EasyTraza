package cat.copernic.EasyTraza.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 *
 * @author bharr
 */
public class NIFoCIFValidator implements ConstraintValidator<ValidNIFoCIF, String> {

    private final NIFValidator nifValidator = new NIFValidator();
    private final CIFValidator cifValidator = new CIFValidator();

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;

        String upper = value.toUpperCase();
        boolean esFormatNIF = Character.isDigit(upper.charAt(0));

        if (esFormatNIF) {
            return nifValidator.isValid(value, context);
        } else {
            return cifValidator.isValid(value, context);
        }
    }
}