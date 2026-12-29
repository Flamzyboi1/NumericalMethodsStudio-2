package com.nmstudio;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class NumericalSolverTest {
    private CalculationRequest splineRequest(String method) {
        CalculationRequest request = new CalculationRequest();
        request.setMethod(method);
        request.setN(3);
        request.setXValues("0, 1, 2");
        request.setYValues("1, 2, 5");
        request.setA(0);
        request.setB(2);
        request.setX0(1);
        request.setH(0.5);
        return request;
    }

    @Test
    void quadraticSplineReturnsEvaluationAndOutputRows() {
        Map<String, Object> output = new NumericalSolver().solve(splineRequest("quadratic-spline"));

        assertEquals(2.0, (Double) output.get("result"), 1e-10);
        assertEquals(1.0, (Double) output.get("evaluationX"), 1e-10);

        List<?> rows = (List<?>) output.get("rows");
        assertEquals(5, rows.size());
        assertEquals(2.0, (Double) ((Map<?, ?>) rows.get(2)).get("splineValue"), 1e-10);
    }

    @Test
    void cubicSplineReturnsEvaluationAndInterpolatesEveryDataPoint() {
        Map<String, Object> output = new NumericalSolver().solve(splineRequest("cubic-spline"));

        assertEquals(2.0, (Double) output.get("result"), 1e-10);
        List<?> rows = (List<?>) output.get("rows");
        assertEquals(5, rows.size());
        assertEquals(1.0, (Double) ((Map<?, ?>) rows.get(0)).get("splineValue"), 1e-10);
        assertEquals(2.0, (Double) ((Map<?, ?>) rows.get(2)).get("splineValue"), 1e-10);
        assertEquals(5.0, (Double) ((Map<?, ?>) rows.get(4)).get("splineValue"), 1e-10);
    }
}
