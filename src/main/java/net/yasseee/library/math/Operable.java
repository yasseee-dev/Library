package net.yasseee.library.math;

/**
 * Defines a contract for types that support basic arithmetic operations
 * (addition, subtraction, multiplication, and division) with another value
 * of the same type.
 *
 * @param <T> the type of the operand and the resulting value
 */
public interface Operable<T> {

    /**
     * Adds another value to this value and returns the result.
     *
     * @param other the value to add; must not be {@code null}
     * @return the sum of this value and {@code other}
     */
    T add(T other);

    /**
     * Subtracts another value from this value and returns the result.
     *
     * @param other the value to subtract; must not be {@code null}
     * @return the difference between this value and {@code other}
     */
    T sub(T other);

    /**
     * Multiplies this value by another value and returns the result.
     *
     * @param other the value to multiply by; must not be {@code null}
     * @return the product of this value and {@code other}
     */
    T mul(T other);

    /**
     * Divides this value by another value and returns the result.
     *
     * @param other the divisor value; must not be {@code null}
     * @return the quotient of this value divided by {@code other}
     * @throws ArithmeticException if division by zero or an invalid arithmetic condition occurs
     */
    T div(T other);
}
