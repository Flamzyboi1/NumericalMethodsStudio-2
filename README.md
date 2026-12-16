# Numerical Methods Studio

A Spring Boot + Java 17 + Thymeleaf/HTML application for numerical methods. No Python runtime or Python source is used by the application.

## Open in Eclipse
1. Extract `NumericalMethodsStudio.zip`.
2. In Eclipse choose **File → Import → Maven → Existing Maven Projects**.
3. Select the extracted `NumericalMethodsStudio` folder and finish. Wait for Maven dependencies to download.
4. Ensure Eclipse is configured with a JDK 17 or newer.
5. Open `src/main/java/com/nmstudio/NumericalMethodsApplication.java` and choose **Run As → Java Application** (or Spring Boot App if Spring Tools is installed).
6. Open `http://localhost:8080` in a browser.

Alternatively, from the project folder run `mvn spring-boot:run`.

## Included methods
- Rootfinding: Bisection, False Position, Newton (central numerical derivative), Secant, Fixed Point.
- Interpolation: Linear, quadratic (3-point) and cubic (4-point) polynomial interpolation; quadratic and natural cubic spline interpolation. Interpolation and spline methods accept an explicitly entered data-point count `n` and comma-separated x/y data. Spline output bounds `a`, `b`, and step `h` are entered manually; the application does not infer them.
- Error analysis: Absolute, relative and percentage error.
- Differentiation: Forward and central finite differences.
- Integration: Composite Trapezoidal and Simpson's 1/3 rules.
- ODE: Euler and classical fourth-order Runge–Kutta for a scalar first-order IVP.

The HTML interface includes a clickable mathematical keyboard, responsive layout, iteration/result table and CSV export.

## Expression syntax
Use `x` for the independent variable and `y` for the dependent variable in ODEs. Supported examples: `x^2 - 2`, `sin(x)`, `sqrt(x)`, `log(x)`, `exp(x)`, `abs(x)`, `pi*x`. Use explicit multiplication: `2*x`, not `2x`. Trigonometric functions use radians. Use parentheses around function arguments.

## Reliability notes
The parser uses exp4j to parse expressions; user expressions are never evaluated as Java or JavaScript source. The backend checks finite inputs/results, invalid domains, zero/near-zero denominators, bracketing requirements, step sizes, iteration counts and maximum workload. Numerical methods are approximations and can fail to converge for unsuitable functions or starting values. No numerical application can guarantee that every arbitrary equation has a valid solution or that every method converges. The app reports these cases instead of claiming a result.

## Important scope
This is a working first version, not yet a complete implementation of every item in the lecture PDFs. Newton divided differences, Gaussian elimination, Jacobi iteration, Taylor-series evaluation, higher-order Taylor ODE methods and coupled systems of ODEs are not yet implemented in this version; they are deliberately not presented as working calculator options.
