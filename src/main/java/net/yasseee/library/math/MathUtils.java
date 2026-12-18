package net.yasseee.library.math;

public class MathUtils {

    public enum Operator {
        ADD, SUB, MUL, DIV, MOD
    }

    public enum AnswerType {
        SHORT, MEDIUM, LONG, NONE
    }

    public static String[] tokenize(String tokenize) {
        return tokenize.split(" ");
    }

    public static int gcd(int a, int b) {
        while(true) {
            int q = a / b;
            int r = a % b;
            if (r == 0) {
                return b;
            } else {
                a = b;
                b = r;
            }
        }
    }

    public static int factorial(int f) {
        if(f == 0 || f == 1) {
            return 1;
        }
        return f * factorial(f - 1);
    }
}
