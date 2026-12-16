package com.nmstudio;
import net.objecthunter.exp4j.Expression; import net.objecthunter.exp4j.ExpressionBuilder;
import java.util.*;
/** Safe mathematical expression evaluation. User input is parsed as an expression, never executed as Java/JavaScript. */
public final class ExpressionEngine {
 private ExpressionEngine(){}
 private static final Set<String> FUNCTIONS=Set.of("sin","cos","tan","asin","acos","atan","sinh","cosh","tanh","sqrt","abs","log","log10","log2","exp","floor","ceil","round");
 public static double eval(String source, Map<String,Double> vars){
  if(source==null||source.isBlank()) throw new IllegalArgumentException("Enter a mathematical expression.");
  String s=source.replace('×','*').replace('÷','/').replace('−','-').replace("π","pi").replace("√(","sqrt(").replace("^","^");
  s=s.replaceAll("(?i)\\bpi\\b","pi").replaceAll("(?i)\\be\\b","e");
  if(s.length()>500) throw new IllegalArgumentException("Expression is too long (maximum 500 characters).");
  // Reject unsupported characters and identifiers before handing input to the parser.
  if(!s.matches("[A-Za-z0-9_+\\-*/^().,!%\\s]+")) throw new IllegalArgumentException("Unsupported character in expression.");
  Set<String> allowed=new HashSet<>(FUNCTIONS); allowed.addAll(vars.keySet()); allowed.add("pi"); allowed.add("e");
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("[A-Za-z_][A-Za-z_0-9]*").matcher(s);
  while(m.find()){ String id=m.group().toLowerCase(Locale.ROOT); if(!allowed.contains(id)) throw new IllegalArgumentException("Unknown symbol: "+m.group()+". Available variables: "+vars.keySet()); }
  try {
   ExpressionBuilder builder=new ExpressionBuilder(s);
   Set<String> names=new HashSet<>(vars.keySet());
   builder.variables(names); Expression ex=builder.build(); vars.forEach(ex::setVariable);
   double value=ex.evaluate(); if(!Double.isFinite(value)) throw new IllegalArgumentException("The expression produced a non-finite result. Check its domain (for example, division by zero or an invalid logarithm)."); return value;
  } catch(IllegalArgumentException ex){throw ex;} catch(Exception ex){throw new IllegalArgumentException("Could not parse/evaluate expression. Check brackets, operators and function names.");}
 }
 public static double f(String s,double x){return eval(s,Map.of("x",x));}
 public static double fxy(String s,double x,double y){return eval(s,Map.of("x",x,"y",y));}
}
