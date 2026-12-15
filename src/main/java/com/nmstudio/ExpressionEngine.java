package com.nmstudio;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;
import java.util.*;
import java.util.regex.*;

/** Safe mathematical expression evaluation. Input is parsed, never executed as Java or JavaScript. */
public final class ExpressionEngine {
    private ExpressionEngine() {}

    private static final List<Function> EXTENDED_FUNCTIONS = List.of(
        unary("cot", x -> 1.0 / Math.tan(x)),
        unary("sec", x -> 1.0 / Math.cos(x)),
        unary("csc", x -> 1.0 / Math.sin(x)),
        unary("coth", x -> 1.0 / Math.tanh(x)),
        unary("sech", x -> 1.0 / Math.cosh(x)),
        unary("csch", x -> 1.0 / Math.sinh(x)),
        unary("asinh", x -> Math.copySign(Math.log(Math.abs(x) + Math.hypot(x, 1.0)), x)),
        unary("acosh", x -> {
            if (x < 1.0) throw new IllegalArgumentException("acosh(x) requires x ≥ 1.");
            return Math.log(x + Math.sqrt(x - 1.0) * Math.sqrt(x + 1.0));
        }),
        unary("atanh", x -> {
            if (Math.abs(x) >= 1.0) throw new IllegalArgumentException("atanh(x) requires -1 < x < 1.");
            return 0.5 * Math.log((1.0 + x) / (1.0 - x));
        }),
        unary("acot", x -> Math.atan2(1.0, x)),
        unary("asec", x -> {
            if (Math.abs(x) < 1.0) throw new IllegalArgumentException("asec(x) requires |x| ≥ 1.");
            return Math.acos(1.0 / x);
        }),
        unary("acsc", x -> {
            if (Math.abs(x) < 1.0) throw new IllegalArgumentException("acsc(x) requires |x| ≥ 1.");
            return Math.asin(1.0 / x);
        })
    );

    @FunctionalInterface private interface DoubleUnary { double apply(double x); }
    private static Function unary(String name, DoubleUnary operation) {
        return new Function(name, 1) {
            @Override public double apply(double... args) { return operation.apply(args[0]); }
        };
    }

    public static double eval(String source, Map<String,Double> vars) {
        if (source == null || source.isBlank()) throw new IllegalArgumentException("Enter a mathematical expression.");
        String s = normalize(source);
        if (s.length() > 500) throw new IllegalArgumentException("Expression is too long (maximum 500 characters).");
        if (!s.matches("[a-zA-Z0-9_+\\-*/^().,!%\\s]+")) throw new IllegalArgumentException("Unsupported character in expression. Use the on-screen mathematical keyboard for supported symbols.");
        Set<String> allowed = new HashSet<>(vars.keySet()); allowed.add("pi"); allowed.add("e");
        Matcher matcher = Pattern.compile("[A-Za-z_][A-Za-z_0-9]*").matcher(s);
        while (matcher.find()) {
            String id = matcher.group().toLowerCase(Locale.ROOT);
            if (!allowed.contains(id) && !isFunction(id)) throw new IllegalArgumentException("Unknown symbol or function: " + matcher.group() + ". Available variables: " + vars.keySet());
        }
        try {
            ExpressionBuilder builder = new ExpressionBuilder(s);
            builder.variables(new HashSet<>(vars.keySet()));
            for (Function function : EXTENDED_FUNCTIONS) builder.function(function);
            Expression expression = builder.build();
            vars.forEach(expression::setVariable);
            double value = expression.evaluate();
            if (!Double.isFinite(value)) throw new IllegalArgumentException("The expression produced a non-finite result. Check its domain (for example, division by zero, a reciprocal function at a zero, or an invalid logarithm).");
            return value;
        } catch (IllegalArgumentException ex) { throw ex; }
        catch (Exception ex) { throw new IllegalArgumentException("Could not parse/evaluate the equation. Check brackets, operators, function names and multiplication."); }
    }

    private static boolean isFunction(String name) {
        return Set.of("sin","cos","tan","cot","sec","csc","asin","acos","atan","acot","asec","acsc",
            "sinh","cosh","tanh","coth","sech","csch","asinh","acosh","atanh",
            "sqrt","abs","log","ln","log10","log2","exp","floor","ceil","round").contains(name);
    }

    private static String normalize(String source) {
        String s = source.trim().toLowerCase(Locale.ROOT).replace('×','*').replace('÷','/').replace('−','-').replace("π","pi");
        s=s.replace("√(","sqrt(");
        s=s.replaceAll("\\bln\\s*\\(","log(").replaceAll("\\blg\\s*\\(","log10(");
        s=s.replaceAll("\\barcsin\\s*\\(","asin(").replaceAll("\\barccos\\s*\\(","acos(").replaceAll("\\barctan\\s*\\(","atan(");
        // Accept conventional implicit multiplication: 2x, 3(x+1), x(x-1), and 2cosh(x).
        String fn="sin|cos|tan|cot|sec|csc|asin|acos|atan|acot|asec|acsc|sinh|cosh|tanh|coth|sech|csch|asinh|acosh|atanh|sqrt|abs|log10|log2|log|exp|floor|ceil|round";
        s=s.replaceAll("(\\d)(?=(x|y|pi|e|\\())","$1*");
        s=s.replaceAll("([xy)])(?=(x|y|pi|e|\\())","$1*");
        s=s.replaceAll("(pi|e)(?=(x|y|\\())","$1*");
        s=s.replaceAll("(\\d)(?=("+fn+")\\()","$1*");
        return s;
    }
    public static double f(String expression,double x){return eval(expression,Map.of("x",x));}
    public static double fxy(String expression,double x,double y){return eval(expression,Map.of("x",x,"y",y));}
}
