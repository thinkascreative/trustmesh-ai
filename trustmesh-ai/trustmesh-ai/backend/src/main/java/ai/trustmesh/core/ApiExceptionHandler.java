package ai.trustmesh.core;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(IllegalArgumentException.class)
 ResponseEntity<?> badRequest(IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error","BAD_REQUEST","message",e.getMessage())); }
 @ExceptionHandler(java.util.NoSuchElementException.class)
 ResponseEntity<?> notFound(java.util.NoSuchElementException e) { return ResponseEntity.status(404).body(Map.of("error","NOT_FOUND","message",e.getMessage())); }
}
