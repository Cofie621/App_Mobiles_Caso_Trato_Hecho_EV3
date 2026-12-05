package cl.tratohecho.api.controller;

import cl.tratohecho.api.dto.RespuestaSimple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte los errores en respuestas JSON { success: false, mensaje }. */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    // Falla una validación (@NotEmpty en items) → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaSimple validacion(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return new RespuestaSimple(false, mensaje);
    }

    // JSON mal formado o vacío → 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaSimple jsonInvalido(HttpMessageNotReadableException e) {
        return new RespuestaSimple(false, "El cuerpo de la petición no es un JSON válido");
    }

    // Cualquier otro error (por ejemplo MySQL apagado) → 500
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RespuestaSimple general(Exception e) {
        log.error("Error no controlado", e);
        return new RespuestaSimple(false, "Error interno del servidor");
    }
}
