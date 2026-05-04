package cat.copernic.EasyTraza.validation;

/**
 *
 * @author bharr
 */

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MateriaPrimeraOmplertaValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface MateriaPrimeraOmplerta {
    String message() default "La matèria primera és obligatòria";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
