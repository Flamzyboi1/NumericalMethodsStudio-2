package com.nmstudio;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;
import java.util.*;
import java.util.function.DoubleUnaryOperator;

/** Safe mathematical expression evaluation. User input is parsed as an expression, never executed as Java/JavaScript. */
public final class ExpressionEngine {
    private ExpressionEngine() {}

    private static final Set<String> FUNCTIONS = Set.of(
        "sin", "cos", "tan", "cot", "sec", "csc",
        "asin", "acos", "atan",
        "sinh", "cosh", "tanh", "coth", "sech", "csch",
        "asinh", "acosh", "atanh",
        "sqrt", "abs", "log", "ln", "log10", "log2", "exp",
        "floor", "ceil", "round"
    );

    private static Function unary(String name, DoubleUnaryOperator operation) {
        return new Function(name, 1) {
            @Override
            public double apply(double... args) {
                return operation.applyAsDouble(args[0]);
            }
        };
    }

    private static List<Function> customFunctions() {
        return List.of(
            unary("cot", x -> 1.0 / Math.tan(x)),
            unary("sec", x -> 1.0 / Math.cos(x)),
            unary("csc", x -> 1.0 / Math.sin(x)),
            unary("coth", x -> 1.0 / Math.tanh(x)),
            unary("sech", x -> 1.0 / Math.cosh(x)),
            unary("csch", x -> 1.0 / Math.sinh(x)),
            unary("asinh", x -> Math.copySign(Math.log(Math.abs(x) + Math.hypot(x, 1.0)), x)),
            unary("acosh", x -> Math.log(x + Math.sqrt(x - 1.0) * Math.sqrt(x + 1.0))),
            unary("atanh", x -> 0.5 * Math.log((1.0 + x) / (1.0 - x))),
            unary("round", x -> Math.floor(x + 0.5))
        );
    }

    public static double eval(String source, Map<String, Double> vars) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Enter a mathematical expression.");
        }

        String s = source.replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace("π", "pi")
            .replace("√(", "sqrt(");

        s = s.replaceAll("(?i)\\bln\\s*\\(", "log(")
            .replaceAll("(?i)\\bpi\\b", "pi")
            .replaceAll("(?i)\\be\\b", "e");

        if (s.length() > 500) {
            throw new IllegalArgumentException("Expression is too long (maximum 500 characters).");
        }
        if (!s.matches("[A-Za-z0-9_+\\-*/^().,!%\\s]+")) {
            throw new IllegalArgumentException("Unsupported character in expression.");
        }

        Set<String> allowed = new HashSet<>(FUNCTIONS);
        allowed.addAll(vars.keySet());
        allowed.add("pi");
        allowed.add("e");

        java.util.regex.Matcher matcher = java.util.regex.Pattern
            .compile("[A-Za-z_][A-Za-z_0-9]*")
            .matcher(s);
        while (matcher.find()) {
            String identifier = matcher.group().toLowerCase(Locale.ROOT);
            if (!allowed.contains(identifier)) {
                throw new IllegalArgumentException(
                    "Unknown symbol: " + matcher.group() + ". Available variables: " + vars.keySet()
                );
            }
        }

        try {
            ExpressionBuilder builder = new ExpressionBuilder(s);
            builder.functions(customFunctions().toArray(Function[]::new));
            builder.variables(new HashSet<>(vars.keySet()));
            Expression expression = builder.build();
            vars.forEach(expression::setVariable);

            double value = expression.evaluate();
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                    "The expression produced a non-finite result. Check its domain (for example, division by zero or an invalid logarithm)."
                );
            }
            return value;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                "Could not parse/evaluate expression. Check brackets, operators and function names."
            );
        }
    }

    public static double f(String expression, double x) {
        return eval(expression, Map.of("x", x));
    }

    public static double fxy(String expression, double x, double y) {
        return eval(expression, Map.of("x", x, "y", y));
    }
}
