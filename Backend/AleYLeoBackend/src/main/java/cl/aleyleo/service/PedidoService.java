package cl.aleyleo.service;

import static org.springframework.http.HttpStatus.*;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.model.*;
import cl.aleyleo.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {
  private final PedidoRepository pedidos;
  private final ProductoRepository productos;
  private final UsuarioRepository usuarios;

  public PedidoService(PedidoRepository p, ProductoRepository pr, UsuarioRepository u) {
    pedidos = p;
    productos = pr;
    usuarios = u;
  }

  public List<Pedido> listar(String email, boolean admin) {
    return admin
        ? pedidos.findAllByOrderByIdDesc()
        : pedidos.findByClienteEmailOrderByIdDesc(email);
  }

  public Pedido obtener(long id, String email, boolean admin) {
    Pedido p =
        pedidos
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pedido no encontrado"));
    if (!admin && !p.cliente.email.equals(email))
      throw new ResponseStatusException(FORBIDDEN, "Pedido de otra cuenta");
    return p;
  }

  @Transactional
  public Pedido comprar(String email, Compra datos, UUID clave) {
    if (!datos.pagoSimulado())
      throw new ResponseStatusException(BAD_REQUEST, "Confirma el pago simulado");
    Usuario cliente = (clave == null ? usuarios.findByEmail(email) : usuarios.bloquearPorEmail(email))
        .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED));
    if (clave != null) {
      var anterior = pedidos.findByClienteEmailAndClaveCompra(email, clave);
      if (anterior.isPresent()) {
        Pedido pedido = anterior.get();
        boolean mismosItems = pedido.detalles.size() == datos.items().size()
            && pedido.detalles.stream().allMatch(detalle -> datos.items().stream().anyMatch(
                linea -> linea.productoId().equals(detalle.productoId) && linea.cantidad() == detalle.cantidad));
        if (!mismosItems || !pedido.direccion.equals(datos.direccion().trim()))
          throw new ResponseStatusException(CONFLICT, "La clave de compra ya corresponde a otro pedido");
        return pedido;
      }
    }
    Pedido pedido = new Pedido();
    pedido.cliente = cliente;
    pedido.claveCompra = clave;
    pedido.direccion = datos.direccion().trim();
    Set<Long> ids = new HashSet<>();
    // Orden estable de bloqueos para evitar compras simultáneas sobre el mismo stock.
    for (Linea linea :
        datos.items().stream().sorted(Comparator.comparing(Linea::productoId)).toList()) {
      if (!ids.add(linea.productoId()))
        throw new ResponseStatusException(BAD_REQUEST, "Producto repetido en el pedido");
      Producto p =
          productos
              .bloquear(linea.productoId())
              .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado"));
      if (!p.activo || p.stock < linea.cantidad())
        throw new ResponseStatusException(CONFLICT, "Stock insuficiente para " + p.nombre);
      DetallePedido d = new DetallePedido();
      d.productoId = p.id;
      d.nombre = p.nombre;
      d.precio = p.precio;
      d.cantidad = linea.cantidad();
      pedido.detalles.add(d);
      pedido.total += p.precio * linea.cantidad();
      p.stock -= linea.cantidad();
    }
    return pedidos.save(pedido);
  }

  @Transactional
  public Pedido estado(long id, String nuevo) {
    Pedido p =
        pedidos
            .bloquear(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pedido no encontrado"));
    boolean valido =
        (p.estado.equals("RECIBIDO") && nuevo.equals("EN_PREPARACION"))
            || (p.estado.equals("EN_PREPARACION") && nuevo.equals("FINALIZADO"));
    if (!valido) throw new ResponseStatusException(CONFLICT, "Cambio de estado no permitido");
    p.estado = nuevo;
    return p;
  }
}
