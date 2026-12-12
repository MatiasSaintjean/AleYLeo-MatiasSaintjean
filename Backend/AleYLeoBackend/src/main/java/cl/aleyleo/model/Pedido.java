package cl.aleyleo.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "pedidos")
public class Pedido {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @ManyToOne(optional = false)
  public Usuario cliente;

  public Instant fecha = Instant.now();

  @Column(nullable = false)
  public String direccion;

  public long total;
  public String estado = "RECIBIDO";
  public String pago = "SIMULADO";

  @com.fasterxml.jackson.annotation.JsonIgnore
  public UUID claveCompra;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  @JoinColumn(name = "pedido_id")
  public List<DetallePedido> detalles = new ArrayList<>();
}
