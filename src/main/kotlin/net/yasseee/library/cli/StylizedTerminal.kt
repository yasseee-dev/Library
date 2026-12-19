@file:JvmName("StylizedTerminal")
package net.yasseee.library.cli

import net.yasseee.library.cli.ansi.Color
import net.yasseee.library.cli.ansi.RESET
import net.yasseee.library.cli.ansi.Style
import net.yasseee.library.cli.ansi.ansiBuilder
import java.io.PrintStream
import java.util.Locale
import kotlin.collections.iterator

var output: PrintStream = System.out;
var error: PrintStream = System.err;
var terminalLength: Int = 60;

fun resetOut() {
    output = System.out
    error = System.err
}
fun resetLength() {
    terminalLength = 60
}

fun reset() {
    output.print(RESET)
}
@JvmOverloads fun print(msg: Any, color: Color? = null, style: Style? = Style.NORMAL, bgColor: Color? = null) {
    if(color != null) {
        output.print(ansiBuilder(color, style, false) + msg)
    } else if(bgColor != null) {
        output.print(ansiBuilder(color, style, bgColor, false, bgHighlight = false) + msg)
    } else {
        output.print(msg)
    }
}
@JvmOverloads fun println(msg: Any, color: Color? = null, style: Style? = null, bgColor: Color? = null) {
    print(msg, color, style, bgColor)
    println()
}
@JvmOverloads fun err(msg: Any, color: Color? = null, style: Style? = null, bgColor: Color? = null) {
    println(msg, color, style, bgColor)
}

fun success(msg: Any) {
    println("$msg [✔] $RESET", Color.BR_GREEN, Style.NORMAL)
}
fun error(msg: Any) {
    println("$msg [❌] $RESET", Color.BR_RED, Style.NORMAL)
}
fun warning(msg: Any) {
    println("$msg [!} $RESET", Color.BR_YELLOW, Style.NORMAL)
}
fun info(msg: Any) {
    println("$msg [i] $RESET", Color.BR_BLUE, Style.NORMAL)
}

fun printHeader(title: Any, color: Color, style: Style) {
    val longitude = title.toString().length
    val total = terminalLength - 2 - longitude
    val paddingSize = total / 2

    val leftBuilder = StringBuilder("║")
    leftBuilder.repeat(" ", paddingSize)
    val leftPadding = leftBuilder.toString()

    val rightBuilder = StringBuilder("║")
    rightBuilder.repeat(" ", total - paddingSize - 1)
    val rightPadding = rightBuilder.reverse().toString()

    val lengthBuilder = StringBuilder("═")
    lengthBuilder.repeat("═", terminalLength - 3)
    val length = lengthBuilder.toString()

    val msg =
        "╔$length╗\n$leftPadding $title$rightPadding\n╚$length╝$RESET"
    println(msg, color, style)
}
fun printDivider(color: Color, style: Style) {
    val builder = StringBuilder().repeat("═", terminalLength)
    println(builder.toString() + RESET, color, style)
}

fun progressBar(progress: Double, total: Double, color: Color) {
    val remaining = total - progress
    val percentage = progress / total * 100

    var builder = StringBuilder()
    builder.repeat("█", progress.toInt())
    val progressText = ansiBuilder(color, Style.BOLD, color,
        highlight = true, bgHighlight = false
    ) + builder.toString();

    builder = StringBuilder()
    builder.repeat(" ", remaining.toInt())
    val remainingText = builder.toString()

    println("$progressText$remainingText$RESET " +
            "${String.format(Locale.US, "%.2f", percentage)}%")
}
fun smartProgressBar(progress: Double, total: Double, color: Color) {
    val multiplier = (terminalLength - 8) / total
    val newProgress = progress * multiplier
    val newTotal = total * multiplier
    progressBar(newProgress, newTotal, color)
}

@JvmOverloads fun printKeyValue(key: Any?, value: Any?, color: Color? = null, style: Style? = Style.NORMAL) {
    val length = (terminalLength - (key.toString().length + (2.0 * value.toString().length))) / 2.0
    val builder = StringBuilder()
    builder.repeat(".", length.toInt())
    val separator = " ${builder.toString()} "
    println("" + key + separator + value + RESET, color, style)
}
@JvmOverloads fun printMap(map: Map<*, *>, color: Color? = null, style: Style? = Style.NORMAL) {
    for(entry in map) {
        printKeyValue(entry.key, entry.value, color, style)
    }
}
@JvmOverloads fun printList(objects: Iterable<*>, key: String, color: Color? = null, style: Style? = Style.NORMAL) {
    for(obj in objects) {
        println("$key $obj $RESET", color, style)
    }
}
@JvmOverloads fun printList(objects: Iterable<*>, color: Color? = null, style: Style? = Style.NORMAL) {
    for((index, obj) in objects.withIndex()) {
        println("${index + 1}. $obj $RESET", color, style)
    }
}
@JvmOverloads fun printAll(color: Color? = null, style: Style? = Style.NORMAL, key: String, vararg objects: Any) {
    printList(objects.iterator() as Iterable<*>, key, color, style)
}
@JvmOverloads fun printAll(color: Color? = null, style: Style? = Style.NORMAL, vararg objects: Any) {
    printList(objects.iterator() as Iterable<*>, color, style)
}