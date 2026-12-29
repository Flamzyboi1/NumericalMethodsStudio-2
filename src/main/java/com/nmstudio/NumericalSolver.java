package com.nmstudio;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class NumericalSolver {
 public Map<String,Object> solve(CalculationRequest r){
  String method=r.getMethod().toLowerCase(Locale.ROOT); String f=r.getExpression();
  finite(r.getA(),"a"); finite(r.getB(),"b"); finite(r.getX0(),"x₀"); finite(r.getY0(),"y₀"); finite(r.getH(),"step size"); finite(r.getTolerance(),"tolerance");
  if(r.getTolerance()<=0) throw new IllegalArgumentException("Tolerance must be greater than zero.");
  if(r.getMaxIterations()<1||r.getMaxIterations()>10000) throw new IllegalArgumentException("Maximum iterations must be between 1 and 10,000.");
  List<Map<String,Object>> rows=new ArrayList<>(); Map<String,Object> out=new LinkedHashMap<>();
  switch(method){
   case "bisection", "false-position", "newton", "secant", "fixed-point" -> root(r,method,rows,out);
   case "trapezoidal", "simpson", "differentiate-forward", "differentiate-central" -> calculus(r,method,rows,out);
   case "euler", "rk4" -> ode(r,method,rows,out);
   case "linear-interpolation" -> { if(r.getB()==r.getA()) throw new IllegalArgumentException("Known x values must be different."); double x=r.getX0(); double y=r.getY0()+(r.getY1()-r.getY0())*(x-r.getA())/(r.getB()-r.getA()); result(out,y,"Interpolated value"); }
   case "quadratic-interpolation", "cubic-interpolation", "quadratic-spline", "cubic-spline" -> interpolate(r,method,rows,out);
   case "error-analysis" -> { double exact=r.getA(), approx=r.getB(); double abs=Math.abs(exact-approx); out.put("absoluteError",abs); out.put("relativeError",exact==0?null:abs/Math.abs(exact)); out.put("percentError",exact==0?null:100*abs/Math.abs(exact)); out.put("summary","Errors computed using exact value a and approximation b."); }
   default -> throw new IllegalArgumentException("This method is not available yet.");
  }
  out.put("rows",rows); return out;
 }
 private void root(CalculationRequest r,String method,List<Map<String,Object>> rows,Map<String,Object> out){
  String f=r.getExpression(); double x=r.getX0(),x1=r.getX1(),a=r.getA(),b=r.getB(),tol=r.getTolerance(); int max=r.getMaxIterations();
  if(method.equals("fixed-point")){ if(r.getSecondExpression().isBlank()) throw new IllegalArgumentException("For fixed-point iteration enter g(x) in the second expression field."); for(int i=0;i<max;i++){double nx=ExpressionEngine.f(r.getSecondExpression(),x); add(rows,i+1,x,nx,Math.abs(nx-x)); if(Math.abs(nx-x)<=tol){result(out,nx,"Approximate fixed point");out.put("converged",true);return;} x=nx;} throw new IllegalArgumentException("Fixed-point iteration did not converge within the iteration limit."); }
  if(method.equals("bisection")||method.equals("false-position")){double fa=ExpressionEngine.f(f,a),fb=ExpressionEngine.f(f,b); if(fa==0){result(out,a,"Root");return;} if(fb==0){result(out,b,"Root");return;} if(fa*fb>0) throw new IllegalArgumentException("The interval must bracket a root: f(a) and f(b) must have opposite signs."); for(int i=1;i<=max;i++){double c=method.equals("bisection")?(a+b)/2:(a*fb-b*fa)/(fb-fa); double fc=ExpressionEngine.f(f,c); add(rows,i,c,fc,Math.abs(b-a)/2); if(Math.abs(fc)<=tol||Math.abs(b-a)/2<=tol){result(out,c,"Approximate root");out.put("converged",true);return;} if(fa*fc<0){b=c;fb=fc;}else{a=c;fa=fc;}} throw new IllegalArgumentException("Root method reached the iteration limit without meeting tolerance.");}
  if(method.equals("newton")){for(int i=1;i<=max;i++){double fx=ExpressionEngine.f(f,x),d=derivative(f,x); if(Math.abs(d)<1e-14) throw new IllegalArgumentException("Derivative is approximately zero; Newton's method cannot continue from this starting value."); double nx=x-fx/d; add(rows,i,nx,ExpressionEngine.f(f,nx),Math.abs(nx-x)); if(Math.abs(nx-x)<=tol||Math.abs(ExpressionEngine.f(f,nx))<=tol){result(out,nx,"Approximate root");out.put("converged",true);return;} x=nx;}}
  if(method.equals("secant")){for(int i=1;i<=max;i++){double f0=ExpressionEngine.f(f,x),f1=ExpressionEngine.f(f,x1); double den=f1-f0; if(Math.abs(den)<1e-14) throw new IllegalArgumentException("Secant denominator is zero or too small."); double nx=x1-f1*(x1-x)/den; add(rows,i,nx,ExpressionEngine.f(f,nx),Math.abs(nx-x1)); if(Math.abs(nx-x1)<=tol){result(out,nx,"Approximate root");out.put("converged",true);return;} x=x1;x1=nx;}}
  throw new IllegalArgumentException("Method did not converge within the iteration limit.");
 }
 private void calculus(CalculationRequest r,String m,List<Map<String,Object>> rows,Map<String,Object> out){String f=r.getExpression();double a=r.getA(),b=r.getB(),h=r.getH(); if(h<=0)throw new IllegalArgumentException("Step size must be greater than zero.");
  if(m.equals("differentiate-forward")||m.equals("differentiate-central")){double x=r.getX0(),v=m.equals("differentiate-forward")?(ExpressionEngine.f(f,x+h)-ExpressionEngine.f(f,x))/h:(ExpressionEngine.f(f,x+h)-ExpressionEngine.f(f,x-h))/(2*h);result(out,v,"Derivative approximation");out.put("atX",x);return;}
  if(b<=a)throw new IllegalArgumentException("Upper bound b must be greater than lower bound a."); int n=(int)Math.ceil((b-a)/h); if(n>10000)throw new IllegalArgumentException("Too many subintervals. Increase the step size (maximum 10,000)."); h=(b-a)/n;
  if(m.equals("trapezoidal")){double sum=(ExpressionEngine.f(f,a)+ExpressionEngine.f(f,b))/2;for(int i=1;i<n;i++)sum+=ExpressionEngine.f(f,a+i*h);result(out,sum*h,"Trapezoidal approximation");}
  else {if(n%2!=0){n++;h=(b-a)/n;}double sum=ExpressionEngine.f(f,a)+ExpressionEngine.f(f,b);for(int i=1;i<n;i++)sum+=(i%2==0?2:4)*ExpressionEngine.f(f,a+i*h);result(out,sum*h/3,"Simpson's 1/3 approximation");}
  out.put("subintervals",n);out.put("stepSize",h);
 }
 private void ode(CalculationRequest r,String m,List<Map<String,Object>> rows,Map<String,Object> out){String f=r.getExpression();double x=r.getX0(),y=r.getY0(),end=r.getB(),h=r.getH();if(h==0)throw new IllegalArgumentException("Step size cannot be zero.");if((end-x)*h<0)throw new IllegalArgumentException("Step size direction must point toward the endpoint.");int n=(int)Math.ceil(Math.abs((end-x)/h));if(n>10000)throw new IllegalArgumentException("Maximum 10,000 steps allowed.");for(int i=0;i<n;i++){double step=Math.copySign(Math.min(Math.abs(h),Math.abs(end-x)),h);double yn;if(m.equals("euler"))yn=y+step*ExpressionEngine.fxy(f,x,y);else{double k1=ExpressionEngine.fxy(f,x,y),k2=ExpressionEngine.fxy(f,x+step/2,y+step*k1/2),k3=ExpressionEngine.fxy(f,x+step/2,y+step*k2/2),k4=ExpressionEngine.fxy(f,x+step,y+step*k3);yn=y+step*(k1+2*k2+2*k3+k4)/6;}x+=step;y=yn;finite(y,"computed solution");add(rows,i+1,x,y,Double.NaN);if(Math.abs(end-x)<1e-12)break;}result(out,y,"Approximate y at endpoint");out.put("endpoint",x);}

 private void interpolate(CalculationRequest r,String method,List<Map<String,Object>> rows,Map<String,Object> out) {
  int n=r.getN();
  if(n<3||n>100) throw new IllegalArgumentException("Enter a number of data points n between 3 and 100.");
  double[] xs=readPoints(r.getXPoints(),r.getXValues(),"x values",n), ys=readPoints(r.getYPoints(),r.getYValues(),"y values",n);
  for(int i=1;i<n;i++) if(xs[i]<=xs[i-1]) throw new IllegalArgumentException("Enter x values in strictly increasing order with no duplicates.");
  double x=r.getX0();
  if(method.equals("quadratic-interpolation")||method.equals("cubic-interpolation")){
   int required=method.equals("quadratic-interpolation")?3:4;
   if(n!=required) throw new IllegalArgumentException("This method requires exactly "+required+" data points (set n = "+required+").");
   double value=lagrange(xs,ys,x);
   result(out,value,method.equals("quadratic-interpolation")?"Quadratic interpolated value":"Cubic interpolated value");
   for(int i=0;i<n;i++){Map<String,Object> row=new LinkedHashMap<>();row.put("point",i+1);row.put("x",xs[i]);row.put("y",ys[i]);rows.add(row);}
   out.put("evaluationX",x); return;
  }
  double a=r.getA(),b=r.getB(),h=r.getH();
  if(!(b>a)) throw new IllegalArgumentException("Spline output lower bound a must be less than upper bound b.");
  if(!(h>0)) throw new IllegalArgumentException("Spline output step h must be greater than zero.");
  if(a<xs[0]||b>xs[n-1]) throw new IllegalArgumentException("Spline output bounds must lie within the entered x data range ["+xs[0]+", "+xs[n-1]+"].");
  double[][] coeff=method.equals("quadratic-spline")?quadraticSpline(xs,ys):cubicSpline(xs,ys);
  double value=splineValue(xs,ys,coeff,x);
  result(out,value,method.equals("quadratic-spline")?"Quadratic spline value":"Cubic spline value");
  out.put("evaluationX",x);
  int count=(int)Math.floor((b-a)/h+1e-10)+1;
  if(count>10000) throw new IllegalArgumentException("The selected bounds and step produce more than 10,000 output rows.");
  for(int i=0;i<count;i++){double xx=a+i*h;Map<String,Object> row=new LinkedHashMap<>();row.put("x",xx);row.put("splineValue",splineValue(xs,ys,coeff,xx));rows.add(row);}
  if(Math.abs((a+(count-1)*h)-b)>1e-9){Map<String,Object> row=new LinkedHashMap<>();row.put("x",b);row.put("splineValue",splineValue(xs,ys,coeff,b));rows.add(row);}
 }
 private double[] readPoints(List<Double> points,String text,String label,int n){
  if(points!=null&&points.size()==n){
   double[] values=new double[n];
   for(int i=0;i<n;i++){
    Double value=points.get(i);
    if(value==null) throw new IllegalArgumentException("Enter a numeric value for each of the "+label+".");
    values[i]=value;
    finite(values[i],label);
   }
   return values;
  }
  try{
   return parseList(text,label,n);
  }catch(IllegalArgumentException ex){
   int arrayCount=points==null?0:points.size();
   throw new IllegalArgumentException("Expected exactly "+n+" "+label+". Numeric array contained "+arrayCount+" values; text field was also invalid. "+ex.getMessage());
  }
 }
 private double[] parseList(String text,String label,int n){
  if(text==null) throw new IllegalArgumentException("Enter "+label+".");
  String[] parts=text.trim().split("[,;\\s]+");
  if(parts.length!=n) throw new IllegalArgumentException("The number of "+label+" must equal n ("+n+").");
  double[] values=new double[n];
  try{for(int i=0;i<n;i++){values[i]=Double.parseDouble(parts[i]);finite(values[i],label);}}catch(NumberFormatException e){throw new IllegalArgumentException("Enter valid numeric "+label+" separated by commas.");}
  return values;
 }
 private double lagrange(double[] x,double[] y,double at){
  double sum=0;
  for(int i=0;i<x.length;i++){double term=y[i];for(int j=0;j<x.length;j++)if(i!=j)term*=(at-x[j])/(x[i]-x[j]);sum+=term;}
  finite(sum,"interpolated value");return sum;
 }
 // Coefficients per interval: y = y[i] + b[i]*dx + c[i]*dx^2 (+ d[i]*dx^3).
 private double[][] quadraticSpline(double[] x,double[] y){
  int m=x.length-1;double[][] c=new double[m][3];double[] slopes=new double[m];
  for(int i=0;i<m;i++)slopes[i]=(y[i+1]-y[i])/(x[i+1]-x[i]);
  for(int i=0;i<m;i++){double dx=x[i+1]-x[i];
   c[i][0]=y[i];c[i][1]=i==0?slopes[i]:c[i-1][1]+2*c[i-1][2]*dx;c[i][2]=(y[i+1]-y[i]-c[i][1]*dx)/(dx*dx);
  }
  return c;
 }
 private double[][] cubicSpline(double[] x,double[] y){
  int n=x.length,m=n-1;double[] h=new double[m],alpha=new double[n],l=new double[n],mu=new double[n],z=new double[n],c=new double[n],b=new double[m],d=new double[m];
  for(int i=0;i<m;i++)h[i]=x[i+1]-x[i];
  for(int i=1;i<m;i++)alpha[i]=3*(y[i+1]-y[i])/h[i]-3*(y[i]-y[i-1])/h[i-1];
  l[0]=1;
  for(int i=1;i<m;i++){l[i]=2*(x[i+1]-x[i-1])-h[i-1]*mu[i-1];if(Math.abs(l[i])<1e-14)throw new IllegalArgumentException("Could not construct cubic spline for these points.");mu[i]=h[i]/l[i];z[i]=(alpha[i]-h[i-1]*z[i-1])/l[i];}
  l[m]=1;
  for(int j=m-1;j>=0;j--){c[j]=z[j]-mu[j]*c[j+1];b[j]=(y[j+1]-y[j])/h[j]-h[j]*(c[j+1]+2*c[j])/3;d[j]=(c[j+1]-c[j])/(3*h[j]);}
  double[][] coeff=new double[m][4];for(int i=0;i<m;i++){coeff[i][0]=y[i];coeff[i][1]=b[i];coeff[i][2]=c[i];coeff[i][3]=d[i];}return coeff;
 }
 private double splineValue(double[] x,double[] y,double[][] c,double at){
  if(at<x[0]-1e-10||at>x[x.length-1]+1e-10)throw new IllegalArgumentException("Evaluation x must lie within the data x range.");
  int i=x.length-2;for(int j=0;j<x.length-1;j++)if(at<=x[j+1]){i=j;break;}
  double dx=at-x[i];double value=c[i][0]+c[i][1]*dx+c[i][2]*dx*dx+(c[i].length>3?c[i][3]*dx*dx*dx:0);finite(value,"spline value");return value;
 }

 private double derivative(String f,double x){double d=Math.cbrt(Math.ulp(1.0))*(1+Math.abs(x));return (ExpressionEngine.f(f,x+d)-ExpressionEngine.f(f,x-d))/(2*d);}
 private void add(List<Map<String,Object>> rows,int i,double x,double y,double error){Map<String,Object> row=new LinkedHashMap<>();row.put("iteration",i);row.put("x",x);row.put("value",y);if(Double.isFinite(error))row.put("error",error);rows.add(row);}
 private void result(Map<String,Object> o,double v,String label){finite(v,"result");o.put("label",label);o.put("result",v);}
 private void finite(double v,String name){if(!Double.isFinite(v))throw new IllegalArgumentException(name+" must be a finite number.");}
}
