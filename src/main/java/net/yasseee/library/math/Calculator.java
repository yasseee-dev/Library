package net.yasseee.library.math;

import java.util.ArrayList;
import java.util.Arrays;

public class Calculator {

    public double r;

    public void calculate(String args) {

    }

    public void emdas(String[] tokens) {
        ArrayList<String> list = new ArrayList<>(Arrays.asList(tokens));
        for(int i = 1; i < list.size(); i += 2) {
            String currentToken = list.get(i);
            double a = Double.parseDouble(list.get(i - 1));
            double b = Double.parseDouble(list.get(i + 1));
            switch (currentToken) {
                case "^", "pow", "elevated" -> {
                    list.remove(i + 1);
                    list.remove(i);
                    list.set(i - 1, String.valueOf(Math.pow(a, b)));
                    i -= 2;
                }
                case "root", "rt" -> {
                    list.remove(i + 1);
                    list.remove(i);
                    list.set(i - 1, String.valueOf(Math.pow(b, 1 / a)));
                    i -= 2;
                }

            }
        }
        String[] newTokens = list.toArray(new String[0]);
        mdas(newTokens);
    }

    private void mdas(String[] tokens) {
        ArrayList<String> list = new ArrayList<>(Arrays.asList(tokens));
        for(int i = 1; i < list.size(); i += 2) {
            String currentToken = list.get(i);
            double a = Double.parseDouble(list.get(i - 1));
            double b = Double.parseDouble(list.get(i + 1));
            switch (currentToken) {
                case "*", ".", "x", "mul", "times", "multiplied" -> {
                    list.remove(i + 1);
                    list.remove(i);
                    list.set(i - 1, String.valueOf(a * b));
                    i -= 2;
                }
                case "/", "div", "divided" -> {
                    list.remove(i + 1);
                    list.remove(i);
                    list.set(i - 1, String.valueOf(a / b));
                    i -= 2;
                }
                case "%", "mod", "modulo", "modulus" -> {
                    list.remove(i + 1);
                    list.remove(i);
                    list.set(i - 1, String.valueOf(a % b));
                    i -= 2;
                }

            }
        }
        String[] newTokens = list.toArray(new String[0]);
        addSubtract(newTokens);
    }

    public void addSubtract(String[] tokens) {
        int length = tokens.length;
        double ans = Double.parseDouble(tokens[0]);
        for(int i = 1; i < length; i += 2) {
            switch(tokens[i]) {
                case "+", "add", "plus" ->
                        ans += Double.parseDouble(tokens[i + 1]);
                case "-", "sub", "minus" ->
                        ans -= Double.parseDouble(tokens[i + 1]);
                default -> throw new IllegalArgumentException("Invalid Operator. Try Again.");
            }
        }
        r = ans;
    }

    public double eval(String expression) {
        emdas(MathUtils.tokenize(expression));
        return r;
    }
}
