package cl.aleyleo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detalles_pedido")
public class DetallePedido {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public Long productoId;
  public String nombre;
  public long precio;
  public int cantidad;
}
