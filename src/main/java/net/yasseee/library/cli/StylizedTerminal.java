package net.yasseee.library.cli;

import net.yasseee.library.cli.ansi.Color;
import net.yasseee.library.cli.ansi.Style;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static net.yasseee.library.cli.ansi.Ansi.*;

public class StylizedTerminal {

    private static PrintStream out = System.out;
    public static void setOut(PrintStream out) {
        if(out == null) {
            throw new IllegalArgumentException("PrintStream can't be null.");
        }
        StylizedTerminal.out = out;
    }
    public static void resetOut() {
        out = System.out;
    }

    // region BASIC PRINTING
    public static void print(Object print) {
        out.print(print);
    }
    public static void println(Object print) {
        out.println(print);
    }
    public static void print(Object print, Color color, Style style) {
        out.print(ansiBuilder(color, style) + print + RESET);
    }
    public static void println(Object print, Color color, Style style) {
        out.println(ansiBuilder(color, style) + print + RESET);
    }
    public static void err(Object err) {
        System.err.println(err);
    }
    // endregion

    // region STYLIZED PRINTING
    public static void success(Object msg) {
        println(ansiBuilder(Color.BR_GREEN, Style.NORMAL) + msg + " [✔]" + RESET);
    }
    public static void error(Object msg) {
        println(ansiBuilder(Color.BR_RED, Style.NORMAL) + msg + " [❌]" + RESET);
    }
    public static void warning(Object msg) {
        println(ansiBuilder(Color.BR_YELLOW, Style.NORMAL) + msg + " [!]" + RESET);
    }
    public static void info(Object msg) {
        println(ansiBuilder(Color.BR_BLUE, Style.NORMAL) + msg + " [i]" + RESET);
    }
    // endregion

    // region HEADER & DIVIDER

    public static void printHeader(Object title, Color color, Style style) {
        int longitude = String.valueOf(title).length();
        int total = 58 - longitude;
        int paddingSize = total / 2;

        StringBuilder leftPaddingBuilder = new StringBuilder("║");
        leftPaddingBuilder.repeat(" ", paddingSize);
        String leftPadding = leftPaddingBuilder.toString();

        StringBuilder rightPaddingBuilder = new StringBuilder("║");
        rightPaddingBuilder.repeat(" ", total - paddingSize - 1);
        String rightPadding = rightPaddingBuilder.reverse().toString();
        println(ansiBuilder(color, style)
        + """
                        ╔══════════════════════════════════════════════════════════╗
                        """ + leftPadding + " " + title + rightPadding + """
                        
                        ╚══════════════════════════════════════════════════════════╝
                        """
        );

    }

    public static void printDivider(Color color, Style style) {
        println("============================================================", color, style);
    }

    // endregion

    // region PROGRESS BARS

    public static void progressBar(double progress, double total, Color color) {
        double remaining = total - progress;
        double percentage = (progress / total) * 100;

        StringBuilder progressBuilder = new StringBuilder();
        progressBuilder.repeat("█", (int) progress);
        String progressText = ansiBuilderBG(color, Style.BOLD, true, color,
                false) + progressBuilder.toString();

        StringBuilder remainingBuilder = new StringBuilder();
        remainingBuilder.repeat(" ", (int) remaining);
        String remainingText = remainingBuilder.toString();

        println(progressText + remainingText + RESET + " " + percentage + "%");
    }
    public static void smartProgressBar(double progress, double total, Color color) {
        double multiplier = 50 / total;
        progress *= multiplier;
        total *= multiplier;
        double remaining = total - progress;
        double percentage = (progress / total) * 100;

        StringBuilder progressBuilder = new StringBuilder();
        progressBuilder.repeat("█", (int) progress);
        String progressText = ansiBuilderBG(color, Style.BOLD, true, color,
                false) + progressBuilder.toString();

        StringBuilder remainingBuilder = new StringBuilder();
        remainingBuilder.repeat(" ", (int) remaining);
        String remainingText = remainingBuilder.toString();

        println(progressText + remainingText + RESET + " " + percentage + "%");
    }

    // endregion

    // region LISTS

    public static void printMap(Map<?, ?> map, Color color, Style Style) {
        for(Map.Entry<?, ?> entry : map.entrySet()) {
            printKeyValue(entry.getKey(), entry.getValue(), color, Style);
        }
    }
    public static void printMap(Map<?, ?> map) {
        for(Map.Entry<?, ?> entry : map.entrySet()) {
            printKeyValue(entry.getKey(), entry.getValue());
        }
    }

    public static void printKeyValue(Object key, Object value, Color color, Style style) {
        double points = (60 - (key.toString().length() + (2.0 * value.toString().length())) / 2.0);
        StringBuilder separatorBuilder = new StringBuilder();
        separatorBuilder.repeat(".", (int) points);
        String separator = " " + separatorBuilder.toString() + " ";
        println(key + separator + value + ".", color, style);
    }
    public static void printKeyValue(Object key, Object value) {
        double points = (60 - (key.toString().length() + (2.0 * value.toString().length())) / 2.0);
        StringBuilder separatorBuilder = new StringBuilder();
        separatorBuilder.repeat(".", (int) points);
        String separator = " " + separatorBuilder.toString() + " ";
        println(key + separator + value + ".");
    }

    public static void printList(Collection<?> collection, String key, Color color, Style style) {
        List<?> list = collection.stream().toList();
        for (Object o : list) {
            println(key + " " + o + ".", color, style);
        }
    }
    public static void printList(Collection<?> collection, Color color, Style style) {
        List<?> list = collection.stream().toList();
        for(int i = 0; i < list.size(); i++) {
            println(i + 1 + ". " + list.get(i) + ".", color, style);
        }
    }
    public static void printList(Color color, Style style, String key, Object... objects) {
        List<?> list = Arrays.stream(objects).toList();
        for (Object o : list) {
            println(key + " " + o + ".", color, style);
        }
    }
    public static void printList(Color color, Style style, Object... objects) {
        List<?> list = Arrays.stream(objects).toList();
        for (int i = 0; i < list.size(); i++) {
            println(i + 1 + ". " + list.get(i) + ".", color, style);
        }
    }

    public static void printList(Collection<?> collection) {
        List<?> list = collection.stream().toList();
        for(Object o: list) {
            println(o);
        }
    }
    public static void printAll(Object... objects) {
        for(Object o: objects) {
            println(o);
        }
    }
    // endregion

}
