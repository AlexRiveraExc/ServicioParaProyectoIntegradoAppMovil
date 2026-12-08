package mx.edu.utez.agenda.exception;

import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ErrorHandler {

    // 400 - Errores de las validaciones de los DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validar(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();

        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            errores.put(err.getField(), err.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(errores);
    }

    // 400 - Reglas de negocio (materia repetida, empalme de horario, etc.)
    @ExceptionHandler(CustomBadRequestException.class)
    public ResponseEntity<Map<String, String>> badRequest(CustomBadRequestException ex) {
        Map<String, String> error = new LinkedHashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }

    // 404 - El registro no existe
    @ExceptionHandler(CustomNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(CustomNotFoundException ex) {
        Map<String, String> error = new LinkedHashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(404).body(error);
    }
}
