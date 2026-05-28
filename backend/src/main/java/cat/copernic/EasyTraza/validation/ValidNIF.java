package cat.copernic.EasyTraza.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *
 * @author bharr
 */
// ValidNIF.java
@Documented
@Constraint(validatedBy = NIFValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidNIF {
    String message() default "{validation.nif.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
