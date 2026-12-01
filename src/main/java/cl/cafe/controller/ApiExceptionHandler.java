package cl.cafe.controller;

import cl.cafe.dto.Contratos.ErrorVista;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVista> estado(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ErrorVista(e.getReason()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorVista> campos(MethodArgumentNotValidException e) {
        var error = e.getBindingResult().getFieldError();
        return ResponseEntity.badRequest().body(new ErrorVista(error == null ? "Revisa los datos ingresados."
                : "Campo " + error.getField() + ": " + error.getDefaultMessage()));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorVista> formato() {
        return ResponseEntity.badRequest().body(new ErrorVista("Revisa el formato de los datos."));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorVista> duplicado() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorVista("El dato ya existe o está asociado a otro registro."));
    }
}
