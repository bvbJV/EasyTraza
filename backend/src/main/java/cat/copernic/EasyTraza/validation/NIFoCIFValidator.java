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
        char first = upper.charAt(0);

        if (Character.isDigit(first) || first == 'X' || first == 'Y' || first == 'Z') {
        return nifValidator.isValid(value, context);
    } else {
        return cifValidator.isValid(value, context);
    }
    }
}