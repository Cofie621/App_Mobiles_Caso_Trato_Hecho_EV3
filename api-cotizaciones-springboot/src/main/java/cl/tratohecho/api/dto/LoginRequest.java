package cl.tratohecho.api.dto;

/** Cuerpo de POST /api/login. tenantId transporta el nombre que escribe el empleado. */
public record LoginRequest(String tenantId, String correo, String clave) { }
