# Numerical Methods Studio

Spring Boot + Java + Thymeleaf/HTML + CSS + JavaScript numerical methods application.

## Run in Eclipse
1. Extract `NumericalMethodsStudio.zip`.
2. Eclipse → File → Import → Maven → Existing Maven Projects.
3. Select the extracted project folder and finish the import.
4. Wait for Maven dependencies to resolve.
5. Run `src/main/java/com/nmstudio/NumericalMethodsApplication.java` as a Java Application.
6. Open http://localhost:8080.

Java 17 or later is required. If port 8080 is occupied, stop the process using it or set `server.port=8081` in `src/main/resources/application.properties`.

## Equation-only workflow
The main calculator intentionally asks for only two things: a numerical method and a mathematical expression. It automatically selects default numerical parameters and displays them in the result so the user can see what assumptions were made.

- Rootfinding methods scan for a sign-changing interval in a bounded search region. Newton and Secant starting values are selected from the detected interval.
- Differentiation evaluates at x = 0 with h = 0.00001.
- Integration uses [0,1] with 100 subintervals.
- Euler and RK4 interpret the expression as dy/dx = f(x,y), with y(0)=1, over [0,1] using h=0.1.

These defaults make quick equation-only demonstrations possible; they are not universal mathematical truths. For a specific exercise, a different interval, initial condition or evaluation point may be required. Such parameters are shown as assumptions rather than hidden.

Methods that inherently require extra independent data (interpolation data points, an exact value for error analysis, a separately supplied fixed-point map g(x), or a vector of initial conditions for systems of ODEs) are not offered as equation-only calculations. They need dedicated input forms rather than invented values.

## Expression support
Operators: `+ - * / ^`, parentheses, constants `pi` and `e`; implicit multiplication such as `2x` and `3(x+1)` is normalized. Functions include `sin`, `cos`, `tan`, inverse and hyperbolic trigonometric functions, `sqrt`, `abs`, `log`/`ln`, `log10`, `log2`, `exp`, `floor`, `ceil`, and `round`. Trigonometric functions use radians.

Input is parsed by exp4j; it is never executed as JavaScript or Java code. Invalid syntax, unknown symbols, domain errors, non-finite values, and non-convergence return controlled error messages.

## Important limitation
No numerical method can solve every arbitrary equation or guarantee convergence for every starting condition. Automatic search is heuristic and bounded. Always review the displayed assumptions and compare the result with the mathematical problem statement.

## Mathematical keyboard update

The on-screen keyboard is grouped into expandable sections for numeric/operators, trigonometric functions, hyperbolic functions, inverse functions, and logarithms/powers/constants. It includes `sinh`, `cosh`, `tanh`, `coth`, `sech`, `csch`, `asinh`, `acosh`, and `atanh`, as well as reciprocal and inverse trigonometric functions.

The expression engine registers the extended functions as mathematical parser functions (not display-only keyboard labels). Inverse hyperbolic domains are checked (`acosh(x)` requires `x >= 1`; `atanh(x)` requires `-1 < x < 1`). Reciprocal functions that are undefined at a point produce a controlled non-finite/domain error.

Trigonometric and hyperbolic functions use radians. Function names are case-insensitive. Example expressions include `cosh(x)`, `sinh(2*x)`, `sech(x)`, `acosh(2)`, and `atanh(0.5)`.
