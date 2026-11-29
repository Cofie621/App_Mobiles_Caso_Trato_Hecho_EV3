package cl.tratohecho.api.service;

import cl.tratohecho.api.dto.LoginRequest;
import cl.tratohecho.api.dto.LoginResponse;
import cl.tratohecho.api.model.HistorialLogin;
import cl.tratohecho.api.model.Usuario;
import cl.tratohecho.api.repository.HistorialLoginRepository;
import cl.tratohecho.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regla del login (igual que la API anterior):
 * si el correo no existe se registra el empleado; si existe se actualizan su clave y nombre.
 * En ambos casos se guarda el acceso en historial_logins.
 */
@Service
public class LoginService {

    private static final String TENANT = "empresa";

    private final UsuarioRepository usuarios;
    private final HistorialLoginRepository historial;

    public LoginService(UsuarioRepository usuarios, HistorialLoginRepository historial) {
        this.usuarios = usuarios;
        this.historial = historial;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String correo = request.correo().trim();
        String clave = request.clave().trim();
        String nombreIngresado = (request.tenantId() != null && !request.tenantId().isBlank())
                ? request.tenantId().trim()
                : correo;

        Usuario usuario = usuarios.findByCorreo(correo)
                .map(existente -> {
                    existente.setClave(clave);
                    existente.setNombreUsuario(nombreIngresado);
                    return existente;
                })
                .orElseGet(() -> new Usuario(TENANT, correo, clave, nombreIngresado));
        usuario = usuarios.save(usuario);

        historial.save(new HistorialLogin(usuario, correo, usuario.getNombreUsuario()));

        return new LoginResponse(true, "Bienvenido al sistema",
                usuario.getNombreUsuario(), "token-empleado-" + usuario.getId());
    }
}
