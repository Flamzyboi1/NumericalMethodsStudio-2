package com.nmstudio;

import org.springframework.stereotype.Service;
import java.util.*;

/** Numerical methods with equation-only defaults and explicit reporting of inferred parameters. */
@Service
public class NumericalSolver {
    private static final double TOL = 1e-8;
    private static final int MAX_ITER = 200;
    private static final int INTEGRATION_STEPS = 100;

    public Map<String,Object> solve(CalculationRequest request) {
        String method = request.getMethod().toLowerCase(Locale.ROOT);
        String expression = request.getExpression();
        if (expression == null || expression.isBlank()) throw new IllegalArgumentException("Enter a mathematical equation first.");
        List<Map<String,Object>> rows = new ArrayList<>();
        List<String> assumptions = new ArrayList<>();
        Map<String,Object> out = new LinkedHashMap<>();
        switch (method) {
            case "bisection", "false-position", "newton", "secant" -> root(expression, method, rows, out, assumptions);
            case "differentiate-forward", "differentiate-central", "trapezoidal", "simpson" -> calculus(expression, method, rows, out, assumptions);
            case "euler", "rk4" -> ode(expression, method, rows, out, assumptions);
            default -> throw new IllegalArgumentException("This method needs additional mathematical data (such as data points, an exact value, or a separate fixed-point function). It cannot be determined from one equation alone.");
        }
        out.put("rows", rows);
        out.put("assumptions", assumptions);
        return out;
    }

    private void root(String f, String method, List<Map<String,Object>> rows, Map<String,Object> out, List<String> assumptions) {
        double[] bracket = findBracket(f);
        double a, b, fa, fb;
        if (bracket != null) {
            a = bracket[0]; b = bracket[1]; fa = value(f,a); fb = value(f,b);
            assumptions.add("Automatically detected root-search interval: [" + a + ", " + b + "].");
        } else {
            double seed = bestSeed(f);
            a = seed - 1; b = seed + 1; fa = value(f,a); fb = value(f,b);
            assumptions.add("No sign-changing interval was found in the scan. Newton's method will use x₀ = " + seed + "; bracket-based methods may not be suitable.");
            if (!method.equals("newton")) throw new IllegalArgumentException("Could not automatically find a sign-changing interval for this equation. Try a different equation or choose Newton's method.");
        }
        assumptions.add("Tolerance: 1×10⁻⁸; maximum iterations: 200.");
        if (Math.abs(fa) <= TOL) { result(out,a,"Root"); out.put("converged",true); return; }
        if (Math.abs(fb) <= TOL) { result(out,b,"Root"); out.put("converged",true); return; }
        if (method.equals("bisection") || method.equals("false-position")) {
            if (fa * fb > 0) throw new IllegalArgumentException("The automatically selected interval does not bracket a root.");
            for (int i=1;i<=MAX_ITER;i++) {
                double c = method.equals("bisection") ? a+(b-a)/2 : (a*fb-b*fa)/(fb-fa);
                double fc = value(f,c);
                add(rows,i,c,fc,Math.abs(b-a)/2);
                if (Math.abs(fc)<=TOL || Math.abs(b-a)/2<=TOL) { result(out,c,"Approximate root"); out.put("converged",true); return; }
                if (fa*fc<0) { b=c; fb=fc; } else { a=c; fa=fc; }
            }
        } else if (method.equals("newton")) {
            double x = bracket == null ? bestSeed(f) : a+(b-a)/2;
            assumptions.add("Newton starting value x₀ = " + x + ".");
            for (int i=1;i<=MAX_ITER;i++) {
                double fx=value(f,x), d=derivative(f,x);
                if (Math.abs(d)<1e-13) throw new IllegalArgumentException("The derivative is too close to zero at the current estimate. Newton's method cannot safely continue.");
                double nx=x-fx/d, fn=value(f,nx);
                add(rows,i,nx,fn,Math.abs(nx-x));
                if (Math.abs(nx-x)<=TOL || Math.abs(fn)<=TOL) { result(out,nx,"Approximate root"); out.put("converged",true); return; }
                x=nx;
            }
        } else if (method.equals("secant")) {
            double x0=a, x1=b;
            assumptions.add("Secant starting values x₀ = " + x0 + " and x₁ = " + x1 + ".");
            for (int i=1;i<=MAX_ITER;i++) {
                double f0=value(f,x0), f1=value(f,x1), den=f1-f0;
                if (Math.abs(den)<1e-14) throw new IllegalArgumentException("The secant denominator became too small; the method cannot safely continue.");
                double x2=x1-f1*(x1-x0)/den, f2=value(f,x2);
                add(rows,i,x2,f2,Math.abs(x2-x1));
                if (Math.abs(x2-x1)<=TOL || Math.abs(f2)<=TOL) { result(out,x2,"Approximate root"); out.put("converged",true); return; }
                x0=x1; x1=x2;
            }
        }
        throw new IllegalArgumentException("The method did not converge within 200 iterations. The equation may have no real root in the detected region, or the selected method may be unsuitable.");
    }

    /** Scan a bounded interval and reject likely poles/discontinuities by checking the midpoint. */
    private double[] findBracket(String f) {
        double[][] ranges={{-10,10},{-100,100},{-1000,1000}};
        for (double[] range:ranges) {
            int n=4000; double x0=range[0], f0=safeValue(f,x0);
            List<double[]> candidates=new ArrayList<>();
            for(int i=1;i<=n;i++) {
                double x1=range[0]+(range[1]-range[0])*i/n, f1=safeValue(f,x1);
                if(Double.isFinite(f0)&&Double.isFinite(f1)&&f0*f1<0) {
                    double mid=x0+(x1-x0)/2, fm=safeValue(f,mid);
                    if(Double.isFinite(fm) && Math.abs(fm)<=Math.max(Math.abs(f0),Math.abs(f1))*1.01)
                        candidates.add(new double[]{x0,x1});
                }
                x0=x1; f0=f1;
            }
            if(!candidates.isEmpty()) return candidates.stream().min(Comparator.comparingDouble(c->Math.abs((c[0]+c[1])/2))).orElse(null);
        }
        return null;
    }
    private double bestSeed(String f) {
        double bestX=0,best=Math.abs(safeValue(f,0));
        for(int i=-2000;i<=2000;i++) { double x=i/20.0, v=safeValue(f,x); if(Double.isFinite(v)&&Math.abs(v)<best){best=Math.abs(v);bestX=x;} }
        return bestX;
    }

    private void calculus(String f,String method,List<Map<String,Object>> rows,Map<String,Object> out,List<String> assumptions) {
        if(method.equals("differentiate-forward")||method.equals("differentiate-central")) {
            double x=0, h=1e-5, result=method.equals("differentiate-forward")?(value(f,x+h)-value(f,x))/h:(value(f,x+h)-value(f,x-h))/(2*h);
            result(out,result,"Derivative approximation at x = 0");
            assumptions.add("Evaluation point x = 0 (automatic default)."); assumptions.add("Step size h = 0.00001 (automatic numerical differentiation step).");
            Map<String,Object> row=new LinkedHashMap<>();row.put("x",x);row.put("stepSize",h);row.put("derivative",result);rows.add(row);return;
        }
        double a=0,b=1; int n=INTEGRATION_STEPS; double h=(b-a)/n;
        assumptions.add("Integration interval [a,b] = [0,1] (automatic default because no interval was supplied).");
        assumptions.add("Number of subintervals = 100; step size h = 0.01.");
        double sum=value(f,a)+value(f,b);
        if(method.equals("trapezoidal")) {
            sum/=2; for(int i=1;i<n;i++) { double x=a+i*h, y=value(f,x); sum+=y; add(rows,i,x,y,Double.NaN); }
            result(out,sum*h,"Trapezoidal approximation");
        } else {
            for(int i=1;i<n;i++){double x=a+i*h,y=value(f,x);sum+=(i%2==0?2:4)*y;add(rows,i,x,y,Double.NaN);}
            result(out,sum*h/3,"Simpson's 1/3 approximation");
        }
        out.put("subintervals",n);out.put("stepSize",h);
    }

    private void ode(String f,String method,List<Map<String,Object>> rows,Map<String,Object> out,List<String> assumptions) {
        double x=0,y=1,end=1,h=0.1; int steps=10;
        assumptions.add("Initial condition y(0) = 1 (automatic default; change the model if your problem specifies another value).");
        assumptions.add("Integration interval [0,1] with step size h = 0.1 (automatic defaults; 10 steps).");
        assumptions.add("Equation interpreted as dy/dx = f(x,y).");
        for(int i=0;i<steps;i++) {
            double yn;
            if(method.equals("euler")) yn=y+h*ExpressionEngine.fxy(f,x,y);
            else {double k1=ExpressionEngine.fxy(f,x,y),k2=ExpressionEngine.fxy(f,x+h/2,y+h*k1/2),k3=ExpressionEngine.fxy(f,x+h/2,y+h*k2/2),k4=ExpressionEngine.fxy(f,x+h,y+h*k3);yn=y+h*(k1+2*k2+2*k3+k4)/6;}
            x+=h;y=yn;finite(y,"computed solution");add(rows,i+1,x,y,Double.NaN);
        }
        result(out,y,"Approximate y at endpoint");out.put("endpoint",end);
    }

    private double derivative(String f,double x){double d=Math.cbrt(Math.ulp(1.0))*(1+Math.abs(x));return (value(f,x+d)-value(f,x-d))/(2*d);}
    private double value(String f,double x){return ExpressionEngine.f(f,x);}
    private double safeValue(String f,double x){try{return value(f,x);}catch(Exception e){return Double.NaN;}}
    private void add(List<Map<String,Object>> rows,int i,double x,double y,double error){Map<String,Object> row=new LinkedHashMap<>();row.put("iteration",i);row.put("x",x);row.put("value",y);if(Double.isFinite(error))row.put("error",error);rows.add(row);}
    private void result(Map<String,Object> out,double v,String label){finite(v,"result");out.put("label",label);out.put("result",v);}
    private void finite(double v,String name){if(!Double.isFinite(v))throw new IllegalArgumentException(name+" is not finite. Check the equation's mathematical domain.");}
}
