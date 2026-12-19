package net.yasseee.library.cli.ansi

enum class Color(val code: Int) {

    BLACK(30),
    RED(31),
    GREEN(32),
    YELLOW(33),
    BLUE(34),
    PURPLE(35),
    CYAN(36),
    WHITE(37),

    BR_BLACK(90),
    BR_RED(91),
    BR_GREEN(92),
    BR_YELLOW(93),
    BR_BLUE(94),
    BR_PURPLE(95),
    BR_CYAN(96),
    BR_WHITE(97);

    fun code(highlight: Boolean): String {
        return (if(highlight) {
            if(code > 60) {
                code
            }
            code + 60
        } else {
            code
        }).toString()
    }

    fun bg(): String {
        return (this.code + 10).toString()
    }
    fun bg(highlight: Boolean): String {
        return (if(highlight) {
            if(code > 70) {
                code
            }
            code + 70
        } else {
            code + 10
        }).toString()
    }

}