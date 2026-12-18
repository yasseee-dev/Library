package net.yasseee.library.cli.ansi;

public enum Style {

    NORMAL("0;"),
    BOLD("1;"),
    UNDERLINE("4;");

    private final String baseCode;

    Style(String baseCode) {
        this.baseCode = baseCode;
    }

    public String getCode() {
        return baseCode;
    }
}
