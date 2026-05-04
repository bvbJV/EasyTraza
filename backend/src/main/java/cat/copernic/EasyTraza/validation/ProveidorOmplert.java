package cat.copernic.EasyTraza.validation;

/**
 *
 * @author bharr
 */


import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ProveidorOmplertValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProveidorOmplert {
    String message() default "El proveïdor és obligatori";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}