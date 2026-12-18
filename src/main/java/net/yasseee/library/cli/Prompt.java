package net.yasseee.library.cli;

import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.util.Objects;
import java.util.Scanner;

import static net.yasseee.library.cli.StylizedTerminal.*;

public class Prompt {

    public enum Condition {
        POSITIVE, NEGATIVE, ANY
    }
    private final Scanner scan;

    public Prompt(InputStream stream) {
        scan = new Scanner(stream);
    }
    public Prompt() {
        this.scan = new Scanner(System.in);
    }

    public String ask(@Nullable String prompt) {
        print(prompt);
        return scan.next();
    }
    public String askLine(@Nullable String prompt) {
        print(prompt);
        return scan.nextLine();
    }

    public int askInt(@Nullable String prompt, Condition condition) {
        while(true) {
            print(prompt);
            int a;
            try {
                a = scan.nextInt();
            } catch (Exception e) {
                continue;
            }
            if(a > 0 && condition.equals(Condition.POSITIVE)) {
                return a;
            } else if(a < 0 && condition.equals(Condition.NEGATIVE)) {
                return a;
            } else if(condition.equals(Condition.ANY)) {
                return a;
            }
        }
    }
    public int askIntFromRange(@Nullable String prompt, int start, int end) {
        if(start > end) {
            throw new IllegalArgumentException("Start should be lower than end.");
        }
        while(true) {
            print(Objects.requireNonNullElseGet(prompt, () -> "Type in an integer from " + start + " to " + end));
            int a;
            try {
                a = scan.nextInt();
            } catch (Exception e) {
                continue;
            }
            if(a >= start && a <= end) {
                return a;
            }
        }
    }

    public double askDouble(@Nullable String prompt, Condition condition) {
        double a;
        while(true) {
            print(prompt);
            try {
                a = scan.nextDouble();
            } catch (Exception e) {
                continue;
            }
            if(a > 0 && condition.equals(Condition.POSITIVE)) {
                return a;
            } else if(a < 0 && condition.equals(Condition.NEGATIVE)) {
                return a;
            } else if(condition.equals(Condition.ANY)) {
                return a;
            }
        }
    }
    public double askDoubleFromRange(@Nullable String prompt, double start, double end) {
        if(start > end) {
            throw new IllegalArgumentException("Start should be lower than end.");
        }
        while(true) {
            double a;
            print(Objects.requireNonNullElseGet(prompt, () -> "Type in a number from " + start + " to " + end));
            try {
                a = scan.nextDouble();
            } catch (Exception e) {
                continue;
            }
            if(a >= start && a <= end) {
                return a;
            }
        }
    }

    public boolean askBool(@Nullable String prompt) {
        while(true) {
            print(prompt);
            String bool = scan.next();
            switch (bool.toLowerCase()) {
                case "true", "1", "y", "yes", "ok", "okay", "okey", "si", "sí" -> {
                    return true;
                }
                case "false", "0", "n", "no" -> {
                    return false;
                }
            }
        }
    }

    @Override
    public String toString() {
        return "This is a prompt object that helps devs get input from the user.";
    }
}
