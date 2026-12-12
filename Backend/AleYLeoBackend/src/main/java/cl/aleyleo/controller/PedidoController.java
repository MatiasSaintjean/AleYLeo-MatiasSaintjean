package cl.aleyleo.controller;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.model.Pedido;
import cl.aleyleo.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PedidoController {
  private final PedidoService service;

  public PedidoController(PedidoService s) {
    service = s;
  }

  private boolean admin(Authentication a) {
    return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
  }

  @GetMapping("/pedidos")
  public List<Pedido> listar(Authentication a) {
    return service.listar(a.getName(), admin(a));
  }

  @GetMapping("/pedidos/{id}")
  public Pedido detalle(@PathVariable long id, Authentication a) {
    return service.obtener(id, a.getName(), admin(a));
  }

  @PostMapping("/pedidos")
  @ResponseStatus(HttpStatus.CREATED)
  public Pedido comprar(
      @Valid @RequestBody Compra c,
      @RequestHeader(value = "Idempotency-Key", required = false) java.util.UUID clave,
      Authentication a) {
    return service.comprar(a.getName(), c, clave);
  }

  @PatchMapping("/admin/pedidos/{id}/estado")
  public Pedido estado(@PathVariable long id, @Valid @RequestBody Estado e) {
    return service.estado(id, e.estado());
  }
}
