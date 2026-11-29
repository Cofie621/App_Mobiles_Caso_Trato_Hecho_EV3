package cl.tratohecho.api.dto;

/** Respuesta genérica { success, mensaje }. */
public record RespuestaSimple(boolean success, String mensaje) { }
