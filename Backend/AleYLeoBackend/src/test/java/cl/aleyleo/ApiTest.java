package cl.aleyleo;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:pruebas;DB_CLOSE_DELAY=-1",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
@AutoConfigureMockMvc
@Transactional
class ApiTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;

  String token(String email, String clave) throws Exception {
    String respuesta =
        mvc.perform(
                post("/api/auth/login")
                    .contentType("application/json")
                    .content(
                        json.writeValueAsString(java.util.Map.of("email", email, "clave", clave))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.usuario.claveHash").doesNotExist())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return "Bearer " + json.readTree(respuesta).get("token").asText();
  }

  String cliente() throws Exception {
    return token("cliente@aleyleo.test", "Cliente123!");
  }

  String admin() throws Exception {
    return token("admin@aleyleo.test", "Admin123!");
  }

  String compra(int cantidad) {
    return "{\"direccion\":\"Calle Ficticia"
               + " 123\",\"pagoSimulado\":true,\"items\":[{\"productoId\":1,\"cantidad\":"
        + cantidad
        + "}]}";
  }

  @Test
  void catalogoPublicoYAccesoProtegido() throws Exception {
    mvc.perform(get("/api/productos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].nombre").value("Vasija Tierra"));
    mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());
    mvc.perform(delete("/api/admin/productos/1").header("Authorization", cliente()))
        .andExpect(status().isForbidden());
  }

  @Test
  void rechazaCredencialesYTokenFalsos() throws Exception {
    mvc.perform(
            post("/api/auth/login")
                .contentType("application/json")
                .content("{\"email\":\"cliente@aleyleo.test\",\"clave\":\"incorrecta\"}"))
        .andExpect(status().isUnauthorized());
    mvc.perform(get("/api/pedidos").header("Authorization", "Bearer falso"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void compraCalculaTotalDescuentaStockYGuardaDetalle() throws Exception {
    String c = cliente();
    String respuesta =
        mvc.perform(
                post("/api/pedidos")
                    .header("Authorization", c)
                    .contentType("application/json")
                    .content(compra(2)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.total").value(36000))
            .andExpect(jsonPath("$.detalles[0].cantidad").value(2))
            .andExpect(jsonPath("$.pago").value("SIMULADO"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    long id = json.readTree(respuesta).get("id").asLong();
    mvc.perform(get("/api/productos/1")).andExpect(jsonPath("$.stock").value(6));
    mvc.perform(get("/api/pedidos/" + id).header("Authorization", c)).andExpect(status().isOk());
    mvc.perform(
            patch("/api/admin/pedidos/" + id + "/estado")
                .header("Authorization", admin())
                .contentType("application/json")
                .content("{\"estado\":\"FINALIZADO\"}"))
        .andExpect(status().isConflict());
    mvc.perform(
            patch("/api/admin/pedidos/" + id + "/estado")
                .header("Authorization", admin())
                .contentType("application/json")
                .content("{\"estado\":\"EN_PREPARACION\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void reintentoCompraConLaMismaClaveDescuentaStockUnaSolaVez() throws Exception {
    String c = cliente();
    String clave = java.util.UUID.randomUUID().toString();
    String respuesta = mvc.perform(
            post("/api/pedidos")
                .header("Authorization", c)
                .header("Idempotency-Key", clave)
                .contentType("application/json")
                .content(compra(2)))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();
    int id = json.readTree(respuesta).get("id").asInt();
    mvc.perform(
            post("/api/pedidos")
                .header("Authorization", c)
                .header("Idempotency-Key", clave)
                .contentType("application/json")
                .content(compra(2)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(id));
    mvc.perform(
            post("/api/pedidos")
                .header("Authorization", c)
                .header("Idempotency-Key", clave)
                .contentType("application/json")
                .content(compra(3)))
        .andExpect(status().isConflict());
    mvc.perform(get("/api/productos/1")).andExpect(jsonPath("$.stock").value(6));
    mvc.perform(get("/api/pedidos").header("Authorization", c))
        .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  void rechazaStockInsuficienteSinCrearPedido() throws Exception {
    String c = cliente();
    mvc.perform(
            post("/api/pedidos")
                .header("Authorization", c)
                .contentType("application/json")
                .content(compra(999)))
        .andExpect(status().isConflict());
    mvc.perform(get("/api/productos/1")).andExpect(jsonPath("$.stock").value(8));
    mvc.perform(get("/api/pedidos").header("Authorization", c))
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void rechazaCantidadesInvalidas() throws Exception {
    mvc.perform(
            post("/api/pedidos")
                .header("Authorization", cliente())
                .contentType("application/json")
                .content(compra(0)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void registroNoPermiteEscalarRolNiVerPedidosAjenos() throws Exception {
    String c = cliente();
    long pedido =
        json.readTree(
                mvc.perform(
                        post("/api/pedidos")
                            .header("Authorization", c)
                            .contentType("application/json")
                            .content(compra(1)))
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("id")
            .asLong();
    String registro =
        "{\"email\":\"otra@ejemplo.test\",\"nombre\":\"Otra persona\",\"direccion\":\"Dirección"
            + " ficticia 99\",\"clave\":\"Clave123!\",\"rol\":\"ADMIN\"}";
    mvc.perform(post("/api/auth/registro").contentType("application/json").content(registro))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"));
    String otro = token("otra@ejemplo.test", "Clave123!");
    mvc.perform(get("/api/pedidos/" + pedido).header("Authorization", otro))
        .andExpect(status().isForbidden());
    mvc.perform(post("/api/auth/registro").contentType("application/json").content(registro))
        .andExpect(status().isConflict());
  }

  @Test
  void adminGestionaCatalogo() throws Exception {
    String a = admin();
    mvc.perform(
            post("/api/admin/categorias")
                .header("Authorization", a)
                .contentType("application/json")
                .content("{\"nombre\":\"Decoración\"}"))
        .andExpect(status().isCreated());
    mvc.perform(delete("/api/admin/categorias/1").header("Authorization", a))
        .andExpect(status().isConflict());
    mvc.perform(delete("/api/admin/productos/1").header("Authorization", a))
        .andExpect(status().isNoContent());
    mvc.perform(get("/api/productos/1")).andExpect(status().isNotFound());
  }
}
