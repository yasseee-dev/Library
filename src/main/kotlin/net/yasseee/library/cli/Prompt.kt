package net.yasseee.library.cli

import net.yasseee.library.cli.ansi.Color
import net.yasseee.library.cli.ansi.RESET
import net.yasseee.library.cli.ansi.Style
import java.io.InputStream
import java.util.*

class Prompt(var color: Color, var style: Style? = Style.NORMAL, stream: InputStream? = System.`in`) {

    enum class Condition {
        POSITIVE, NEGATIVE, ANY
    }

    private val scan = Scanner(stream)

    private fun print(msg: String) {
        print(msg + RESET, color, style)
    }

    fun ask(prompt: String? = ""): String {
        print(prompt)
        return scan.next()
    }
    fun askLn(prompt: String? = ""): String {
        println(prompt + "", color, style)
        print("> " + RESET)
        return scan.nextLine();
    }

    fun askInt(prompt: String? = "", condition: Condition = Condition.ANY): Int {
        while(true) {
            print(prompt)
            var a: Int
            try {
                a = scan.nextInt()
            } catch (e: Exception) {
                println()
                continue
            }
            return if (a > 0 && condition == Condition.POSITIVE) {  a
            } else if (a < 0 && condition == Condition.NEGATIVE) {  a
            } else if (condition == Condition.ANY) {  a
            } else {  continue }
        }
    }
    fun askIntFromRange(start: Int, end: Int, prompt: String? = "Type in an integer from $start to $end"): Int {
        require(start <= end) { "Start should be lower than end." }
        while (true) {
            print(prompt)
            val a: Int
            try {
                a = scan.nextInt()
            } catch (e: Exception) {
                println()
                continue
            }
            if (a in start..end) return a
        }
    }

    fun askDouble(prompt: String? = "", condition: Condition = Condition.ANY): Double {
        var a: Double
        while (true) {
            print(prompt)
            try {
                a = scan.nextDouble()
            } catch (e: java.lang.Exception) {
                println()
                continue
            }
            return if (a > 0 && condition == Condition.POSITIVE) {  a
            } else if (a < 0 && condition == Condition.NEGATIVE) {  a
            } else if (condition == Condition.ANY) {  a
            } else { continue }
        }
    }
    fun askDoubleFromRange(start: Double, end: Double, prompt: String? = "Type in an number from $start to $end"): Double {
        require(!(start > end)) { "Start should be lower than end." }
        while (true) {
            val a: Double
            print(prompt)
            try {
                a = scan.nextDouble()
            } catch (e: java.lang.Exception) {
                continue
            }
            if (a in start..end) return a
        }
    }

    fun askBool(prompt: String? = ""): Boolean {
        while (true) {
            print(prompt)
            val bool = scan.next()
            when (bool.lowercase()) {
                "true", "1", "y", "yes", "ok", "okay", "okey", "si", "sí", "positive" -> {
                    return true
                }
                "false", "0", "n", "no", "nope", "negative" -> {
                    return false
                }
            }
            println()
        }
    }

}