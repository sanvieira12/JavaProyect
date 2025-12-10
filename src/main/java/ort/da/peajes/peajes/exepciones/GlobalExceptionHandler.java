package ort.da.peajes.peajes.exepciones;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PeajeException.class)
    public ResponseEntity<String> handlePeaje(PeajeException ex) {
        return ResponseEntity.status(299).body(ex.getMessage());
    }
}
