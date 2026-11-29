package cl.tratohecho.api.dto;

/** Respuesta de POST /api/login (mismos campos que LoginResponse de la app). */
public record LoginResponse(boolean success, String mensaje, String nombreUsuario, String token) {

    public static LoginResponse error(String mensaje) {
        return new LoginResponse(false, mensaje, null, null);
    }
}
