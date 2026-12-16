package com.nmstudio;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class ExpressionEngineTest {
 @Test void evaluatesBasicAndTrigExpressions(){assertEquals(2,ExpressionEngine.f("x^2",Math.sqrt(2)),1e-10);assertEquals(1,ExpressionEngine.f("sin(pi/2)",0),1e-10);}
 @Test void rejectsUnknownSymbols(){assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("unknown(x)",2));}
 @Test void rejectsNonFiniteResults(){assertThrows(IllegalArgumentException.class,()->ExpressionEngine.f("1/0",1));}
}
