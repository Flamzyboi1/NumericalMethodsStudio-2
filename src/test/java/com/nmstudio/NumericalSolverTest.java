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
    @Test
    void cubicInterpolationEvaluatesFourPointCubicPolynomial() {
        CalculationRequest request = new CalculationRequest();
        request.setMethod("cubic-interpolation");
        request.setN(4);
        request.setXValues("0, 1, 2, 3");
        request.setYValues("1, 1, 3, 13");
        request.setX0(1.5);

        Map<String, Object> output = new NumericalSolver().solve(request);

        assertEquals(1.375, (Double) output.get("result"), 1e-10);
        assertEquals(1.5, (Double) output.get("evaluationX"), 1e-10);
        List<?> rows = (List<?>) output.get("rows");
        assertEquals(4, rows.size());
        assertEquals(13.0, (Double) ((Map<?, ?>) rows.get(3)).get("y"), 1e-10);
    }

    @Test
    void cubicInterpolationRejectsAnythingOtherThanFourPoints() {
        CalculationRequest request = new CalculationRequest();
        request.setMethod("cubic-interpolation");
        request.setN(3);
        request.setXValues("0, 1, 2");
        request.setYValues("1, 2, 5");
        request.setX0(1);

        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> new NumericalSolver().solve(request)
        );
        assertTrue(error.getMessage().contains("exactly 4 data points"));
    }

    @Test
    void cubicInterpolationAcceptsNumericPointArrays() {
        CalculationRequest request = new CalculationRequest();
        request.setMethod("cubic-interpolation");
        request.setN(4);
        request.setXPoints(List.of(0.0, 1.0, 2.0, 3.0));
        request.setYPoints(List.of(1.0, 1.0, 3.0, 13.0));
        request.setX0(1.5);

        Map<String, Object> output = new NumericalSolver().solve(request);

        assertEquals(1.375, (Double) output.get("result"), 1e-10);
        assertEquals("Cubic interpolated value", output.get("label"));
        assertEquals(4, ((List<?>) output.get("rows")).size());
    }

    @Test
    void cubicInterpolationBindsRealJsonRequestBody() throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        String json = """
            {
              "method":"cubic-interpolation",
              "n":4,
              "xPoints":[0,1,2,3],
              "yPoints":[1,1,3,13],
              "xValues":"0, 1, 2, 3",
              "yValues":"1, 1, 3, 13",
              "x0":1.5
            }
            """;
        CalculationRequest request = mapper.readValue(json, CalculationRequest.class);

        assertEquals(4, request.getN());
        assertEquals(List.of(0.0,1.0,2.0,3.0), request.getXPoints());
        assertEquals(List.of(1.0,1.0,3.0,13.0), request.getYPoints());
        assertEquals("0, 1, 2, 3", request.getXValues());
        assertEquals("1, 1, 3, 13", request.getYValues());
        Map<String,Object> output = new NumericalSolver().solve(request);
        assertEquals(1.375, (Double) output.get("result"), 1e-10);
    }

    @Test
    void cubicInterpolationFallsBackToFourValueTextListsWhenArraysAreShort() {
        CalculationRequest request = new CalculationRequest();
        request.setMethod("cubic-interpolation");
        request.setN(4);
        request.setXPoints(List.of(0.0,1.0,2.0));
        request.setYPoints(List.of(1.0,1.0,3.0));
        request.setXValues("0, 1, 2, 3");
        request.setYValues("1, 1, 3, 13");
        request.setX0(1.5);

        Map<String,Object> output = new NumericalSolver().solve(request);
        assertEquals(1.375, (Double) output.get("result"), 1e-10);
    }

}
