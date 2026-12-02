package cl.tratohecho.api;

import cl.tratohecho.api.model.CotizacionItem;
import cl.tratohecho.api.repository.CotizacionItemRepository;
import cl.tratohecho.api.repository.HistorialLoginRepository;
import cl.tratohecho.api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de los endpoints con MockMvc sobre una base H2 en memoria.
 * Verifican que el JSON sea exactamente el que espera la app Android.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiCotizacionesTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired HistorialLoginRepository historial;
    @Autowired CotizacionItemRepository items;

    @BeforeEach
    void limpiar() {
        historial.deleteAll();
        usuarios.deleteAll();
        items.deleteAll();
    }

    @Test
    void login_conCorreoNuevo_registraUsuarioYGuardaHistorial() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantId\":\"Brandon\",\"correo\":\"empleado1@empresa.cl\",\"clave\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.nombreUsuario").value("Brandon"))
                .andExpect(jsonPath("$.token").exists());

        assertThat(usuarios.findByCorreo("empleado1@empresa.cl")).isPresent();
        assertThat(historial.count()).isEqualTo(1);
    }

    @Test
    void login_conCorreoExistente_noDuplicaUsuario() throws Exception {
        String cuerpo = "{\"tenantId\":\"Ana\",\"correo\":\"ana@empresa.cl\",\"clave\":\"1234\"}";
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk());
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk());

        assertThat(usuarios.count()).isEqualTo(1);
        assertThat(historial.count()).isEqualTo(2);
    }

    @Test
    void login_sinClave_responde401() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantId\":\"Ana\",\"correo\":\"ana@empresa.cl\",\"clave\":\"\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.mensaje").value("Falta correo o contraseña"));
    }

    @Test
    void guardarCotizacion_conItems_losGuardaYLosLista() throws Exception {
        String cuerpo = """
                {"tenantId":"empresa","moneda":"CLP",
                 "items":[{"descripcion":"Teclado Mecánico RGB","precio":35990.0,"cantidad":1,"NombreCliente":"Brandon"}],
                 "subtotal":35990.0,"impuesto":6838.1,"total":42828.1}
                """;
        mvc.perform(post("/api/cotizaciones").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mvc.perform(get("/api/cotizaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].descripcion").value("Teclado Mecánico RGB"))
                .andExpect(jsonPath("$[0].precio").value(35990.0))
                .andExpect(jsonPath("$[0].cantidad").value(1))
                .andExpect(jsonPath("$[0].NombreCliente").value("Brandon"));
    }

    @Test
    void eliminarCotizacion_existente_laBorraDeLaBase() throws Exception {
        Integer id = items.save(new CotizacionItem("Mouse", 14990.0, 1, "Ana")).getId();
        items.save(new CotizacionItem("Teclado", 35990.0, 1, "Ana"));

        mvc.perform(get("/api/cotizaciones"))
                .andExpect(jsonPath("$[0].id").value(id));

        mvc.perform(delete("/api/cotizaciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertThat(items.existsById(id)).isFalse();
        assertThat(items.count()).isEqualTo(1);
    }

    @Test
    void eliminarCotizacion_inexistente_responde404() throws Exception {
        mvc.perform(delete("/api/cotizaciones/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void guardarCotizacion_sinItems_responde400() throws Exception {
        mvc.perform(post("/api/cotizaciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantId\":\"empresa\",\"moneda\":\"CLP\",\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.mensaje").value("No se enviaron ítems para guardar"));
    }

    @Test
    void guardarCotizacion_conDatosIncompletos_usaValoresPorDefecto() throws Exception {
        mvc.perform(post("/api/cotizaciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"descripcion\":\"Mouse\",\"precio\":14990}]}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cotizaciones"))
                .andExpect(jsonPath("$[0].cantidad").value(1))
                .andExpect(jsonPath("$[0].NombreCliente").value("Cliente General"));
    }
}
