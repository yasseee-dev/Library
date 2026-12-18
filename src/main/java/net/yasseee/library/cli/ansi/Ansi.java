package net.yasseee.library.cli.ansi;

public class Ansi {

    public static final String RESET = "\u001B[0m";
    public static final String BASE = "\u001B[";
    public static final String ORIGIN = "\u001B[H";

    // ORDER: BASE + STYLE + COLOR

    public static String ansiBuilder(Color color, Style style) {
        return BASE + style.getCode() + color.getCode() + "m";
    }
    public static String ansiBuilder(Color color, Style style, boolean highIntensity) {
            return BASE + style.getCode() + color.getCode(highIntensity) + "m";
    }

    public static String ansiBuilderBG(Color color, Style style, Color bgColor) {
        return BASE + style.getCode() + color.getCode() + ";" + bgColor.getBG() + "m";
    }
    public static String ansiBuilderBG(Color color, Style style, boolean highIntensity,
                                       Color bgColor, boolean highIntensityBG) {
        return BASE + style.getCode() + color.getCode(highIntensity) + ";" + bgColor.getBG(highIntensityBG) + "m";
    }

    public static void reset() {
        System.out.println(RESET);
    }

}
