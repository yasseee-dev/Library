package net.yasseee.library.cli.ansi;

public enum Color {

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

    private final int baseCode;

    Color(int baseCode) {
        this.baseCode = baseCode;
    }

    public String getCode() {
            return baseCode + "";
    }

    public String getCode(boolean highIntensity) {
        if(highIntensity) {
            return baseCode + 60 + "";
        } else {
            return baseCode + "";
        }
    }

    public String getBG() {
            return baseCode + 10 + "";
    }

    public String getBG(boolean highIntensityBG) {
        if(highIntensityBG) {
            return baseCode + 70 + "";
        } else {
            return baseCode + 10 + "";
        }
    }
}

