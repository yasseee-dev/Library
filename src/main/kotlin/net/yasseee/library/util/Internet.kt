@file:JvmName("Internet")
package net.yasseee.library.util

import java.util.regex.Pattern

private const val EMAIL_REGEX =
    "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
private val EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX)

fun String.isValidEmail(): Boolean {
    if(this.isBlank()) return false
    return EMAIL_PATTERN.matcher(this).matches()
}