package net.yasseee.library.math

/**
 * Defines a contract for types that support basic arithmetic operations
 * (addition, subtraction, multiplication, and division) with another value
 * of the same type.
 *
 * <[O]> the type of the operand and the resulting value
 */
interface Operable<O> {

    /**
     * Adds another value to this value and returns the result.
     *
     * [other] the value to add; must not be `null`
     * @return the sum of this value and `other`
     */
    fun add(other: O): O

    /**
     * Subtracts another value from this value and returns the result.
     *
     * [other] the value to subtract; must not be `null`
     * @return the difference between this value and [other]
     */
    fun sub(other: O): O

    /**
     * Multiplies this value by another value and returns the result.
     *
     * [other] the value to multiply by; must not be `null`
     * @return the product of this value and [other]
     */
    fun mul(other: O): O

    /**
     * Divides this value by another value and returns the result.
     *
     * [other] the divisor value; must not be `null`
     * @return the quotient of this value divided by [other]
     * @throws [ArithmeticException] if division by zero or an invalid arithmetic condition occurs
     */
    fun div(other: O): O
}