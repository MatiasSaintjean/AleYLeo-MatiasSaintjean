package cl.aleyleo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "productos")
public class Producto {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(nullable = false)
  public String nombre;

  @Column(nullable = false, length = 2000)
  public String descripcion;

  @Column(nullable = false)
  public String material;

  @Column(nullable = false)
  public long precio;

  @Column(nullable = false)
  public int stock;

  @ManyToOne(optional = false)
  public Categoria categoria;

  public String imagen;
  public boolean activo = true;
}
