package cl.tratohecho.api.controller;

import cl.tratohecho.api.dto.LoginRequest;
import cl.tratohecho.api.dto.LoginResponse;
import cl.tratohecho.api.service.LoginService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final LoginService service;

    public LoginController(LoginService service) {
        this.service = service;
    }

    /** POST /api/login → 200 con el usuario, o 401 si falta correo o contraseña. */
    @PostMapping
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request.correo() == null || request.correo().isBlank()
                || request.clave() == null || request.clave().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResponse.error("Falta correo o contraseña"));
        }
        return ResponseEntity.ok(service.login(request));
    }
}
