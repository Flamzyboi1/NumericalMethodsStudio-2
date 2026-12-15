package com.nmstudio;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api")
public class CalculationController {
 private final NumericalSolver solver; public CalculationController(NumericalSolver solver){this.solver=solver;}
 @PostMapping("/calculate") public ResponseEntity<Map<String,Object>> calculate(@Valid @RequestBody CalculationRequest request){try{return ResponseEntity.ok(solver.solve(request));}catch(IllegalArgumentException ex){return ResponseEntity.badRequest().body(Map.of("error",ex.getMessage()));}catch(Exception ex){return ResponseEntity.internalServerError().body(Map.of("error","Calculation failed safely. Check the inputs and try again."));}}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok","application","Numerical Methods Studio");}
}
