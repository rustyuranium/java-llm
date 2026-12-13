package org.math;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method, constructor, or local variable that bypasses standard safety
 * checks (such as array bounds validation) or relies on caller-enforced preconditions
 * for performance.
 *
 * <p>Callers must verify all preconditions (such as valid dimensions and in-range
 * indices) before invoking an annotated element, as invalid inputs may result in
 * unchecked runtime exceptions or corrupted computations.
 *
 * <p>This annotation is retained at source level only and does not enforce
 * compile-time {@code try/catch} checks or add runtime overhead.
 *
 * @author Kashinath Anoop
 * @since 0.1.1
 */
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.LOCAL_VARIABLE})
public @interface Dangerous {
    /**
     * {@return a brief explanation of why the annotated element is unsafe and what
     * preconditions the caller must guarantee}
     */
    String value() default "";
}