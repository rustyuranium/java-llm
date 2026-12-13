package org.math;

/**
 * Checked exception thrown when an indexing operation encounters out-of-range
 * row or column coordinates or invalid matrix dimensions.
 *
 * <p>Because this class extends {@link Exception} rather than
 * {@link RuntimeException}, callers are required by the Java compiler to handle
 * it in a {@code try/catch} block or declare it in a {@code throws} clause.
 *
 * @author Kashinath Anoop
 * @since 0.1.1
 */
public class InvalidIndexException extends Exception {
    /**
     * Constructs a new {@code InvalidIndexException} with no detail message.
     */
    public InvalidIndexException() {
        super();
    }

    /**
     * Constructs a new {@code InvalidIndexException} with the specified detail message.
     *
     * @param message explanation of why the index or dimension was invalid
     */
    public InvalidIndexException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code InvalidIndexException} with the specified detail message
     * and underlying cause.
     *
     * @param message explanation of why the index or dimension was invalid
     * @param cause   underlying exception that triggered this error
     */
    public InvalidIndexException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code InvalidIndexException} with the specified cause and a
     * detail message derived from {@code cause}.
     *
     * @param cause underlying exception that triggered this error
     */
    public InvalidIndexException(Throwable cause) {
        super(cause);
    }
}
