@file:JvmName("Ansi")
package net.yasseee.library.cli.ansi

const val RESET = "\u001B[0m"
const val BASE = "\u001B["
const val ORIGIN = "\u001B[H"

fun ansiBuilder(color: Color?, style: Style?, highlight: Boolean = false) =
    "${builder(color, style, highlight)}m"

fun ansiBuilder(color: Color?, style: Style?, bgColor: Color?,
                  highlight: Boolean = false, bgHighlight: Boolean = false) =
    "${builder(color, style, highlight)};${bgColor?.bg(bgHighlight)}m"

private fun builder(color: Color?, style: Style? = Style.NORMAL, highlight: Boolean) =
    "$BASE${style?.code};${color?.code(highlight)}"