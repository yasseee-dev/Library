package net.yasseee.library.math

fun String.tokenize(): Array<String> = this.split(" ").toTypedArray()

fun addSub(tokens: Array<String>): Double {
    val length = tokens.size
    var ans: Double = tokens[0].toDouble()
    for (i in 1 until length step 2) {
        when(tokens[i]) {
            "+", "add", "plus" -> {
                ans += tokens[i + 1].toDouble()
            }
            "-", "sub", "minus" -> {
                ans -= tokens[i + 1].toDouble()
            }
            else -> throw IllegalArgumentException("Invalid operator: ${tokens[i]}")
        }
    }
    return ans
}

fun mulDiv(tokens: Array<String>): Double {
    val tokens = tokens.toMutableList()

    var i = 1
    while(i < tokens.size) {
        val current = tokens[i]
        val a = tokens[i - 1].toDouble()
        val b = tokens[i + 1].toDouble()

        when(current) {

            "*", ".", "x", "mul", "times", "multiplied" -> {
                tokens.removeAt(i + 1)
                tokens.removeAt(i)
                tokens[i - 1] = (a * b).toString()
                i -= 2
            }

            "/", "div", "divided" -> {
                tokens.removeAt(i + 1)
                tokens.removeAt(i)
                tokens[i - 1] = (a / b).toString()
                i -= 2
            }

            "%", "mod", "modulo", "modulus" -> {
                tokens.removeAt(i + 1)
                tokens.removeAt(i)
                tokens[i - 1] = (a % b).toString()
                i -= 2
            }

            else -> i += 2
        }

    }
    return addSub(tokens.toTypedArray())
}