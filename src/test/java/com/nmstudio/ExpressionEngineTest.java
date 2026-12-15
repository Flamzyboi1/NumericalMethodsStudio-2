package com.nmstudio;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class ExpressionEngineTest {
 @Test void evaluatesBasicAndTrigExpressions(){assertEquals(2,ExpressionEngine.f("x^2",Math.sqrt(2)),1e-10);assertEquals(1,ExpressionEngine.f("sin(pi/2)",0),1e-10);}
 @Test void evaluatesHyperbolicAndInverseHyperbolicFunctions(){
  assertEquals(Math.cosh(2),ExpressionEngine.f("cosh(2)",0),1e-10);
  assertEquals(Math.sinh(1),ExpressionEngine.f("sinh(1)",0),1e-10);
  assertEquals(Math.tanh(0.5),ExpressionEngine.f("tanh(0.5)",0),1e-10);
  assertEquals(2,ExpressionEngine.f("acosh(cosh(2))",0),1e-10);
  assertEquals(1,ExpressionEngine.f("asinh(sinh(1))",0),1e-10);
  assertEquals(0.5,ExpressionEngine.f("atanh(tanh(0.5))",0),1e-10);
  assertEquals(1/Math.cosh(1),ExpressionEngine.f("sech(1)",0),1e-10);
 }
 @Test void rejectsInvalidInverseHyperbolicDomains(){
  assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("acosh(0)",0));
  assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("atanh(1)",0));
 }
 @Test void rejectsUnknownSymbols(){assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("unknown(x)",2));}
 @Test void rejectsNonFiniteResults(){assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("1/0",1));}
}
