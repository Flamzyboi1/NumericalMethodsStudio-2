package com.nmstudio;
import jakarta.validation.constraints.*;
public class CalculationRequest {
 @NotBlank private String method; private String expression=""; private String secondExpression="";
 private double a=0,b=1,x0=0,y0=1,x1=1,y1=0,h=0.1,tolerance=1e-8;
 @Min(1) @Max(10000) private int maxIterations=100;
 public String getMethod(){return method;} public void setMethod(String v){method=v;}
 public String getExpression(){return expression;} public void setExpression(String v){expression=v;}
 public String getSecondExpression(){return secondExpression;} public void setSecondExpression(String v){secondExpression=v;}
 public double getA(){return a;} public void setA(double v){a=v;} public double getB(){return b;} public void setB(double v){b=v;}
 public double getX0(){return x0;} public void setX0(double v){x0=v;} public double getY0(){return y0;} public void setY0(double v){y0=v;}
 public double getX1(){return x1;} public void setX1(double v){x1=v;} public double getY1(){return y1;} public void setY1(double v){y1=v;}
 public double getH(){return h;} public void setH(double v){h=v;} public double getTolerance(){return tolerance;} public void setTolerance(double v){tolerance=v;}
 public int getMaxIterations(){return maxIterations;} public void setMaxIterations(int v){maxIterations=v;}
}
