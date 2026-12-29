package com.nmstudio;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
public class CalculationRequest {
 @NotBlank private String method; private String expression=""; private String secondExpression="";
 private double a=0,b=1,x0=0,y0=1,x1=1,y1=0,h=0.1,tolerance=1e-8; private int n=3; private String xValues="0,1,2", yValues="1,2,5"; private List<Double> xPoints,yPoints;
 @Min(1) @Max(10000) private int maxIterations=100;
 public String getMethod(){return method;} public void setMethod(String v){method=v;}
 public String getExpression(){return expression;} public void setExpression(String v){expression=v;}
 public String getSecondExpression(){return secondExpression;} public void setSecondExpression(String v){secondExpression=v;}
 public double getA(){return a;} public void setA(double v){a=v;} public double getB(){return b;} public void setB(double v){b=v;}
 public double getX0(){return x0;} public void setX0(double v){x0=v;} public double getY0(){return y0;} public void setY0(double v){y0=v;}
 public double getX1(){return x1;} public void setX1(double v){x1=v;} public double getY1(){return y1;} public void setY1(double v){y1=v;}
 public double getH(){return h;} public void setH(double v){h=v;} public double getTolerance(){return tolerance;} public void setTolerance(double v){tolerance=v;}
 public int getN(){return n;} public void setN(int v){n=v;} @JsonProperty("xValues") public String getXValues(){return xValues;} @JsonProperty("xValues") @JsonAlias({"xvalues","x_values"}) public void setXValues(String v){xValues=v;} @JsonProperty("yValues") public String getYValues(){return yValues;} @JsonProperty("yValues") @JsonAlias({"yvalues","y_values"}) public void setYValues(String v){yValues=v;} @JsonProperty("xPoints") @JsonAlias({"x_points","xpoints"}) public List<Double> getXPoints(){return xPoints;} @JsonProperty("xPoints") @JsonAlias({"x_points","xpoints"}) public void setXPoints(List<Double> v){xPoints=v;} @JsonProperty("yPoints") @JsonAlias({"y_points","ypoints"}) public List<Double> getYPoints(){return yPoints;} @JsonProperty("yPoints") @JsonAlias({"y_points","ypoints"}) public void setYPoints(List<Double> v){yPoints=v;}
 public int getMaxIterations(){return maxIterations;} public void setMaxIterations(int v){maxIterations=v;}
}
