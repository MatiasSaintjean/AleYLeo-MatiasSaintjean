package cl.aleyleo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(nullable = false, unique = true)
  public String email;

  @Column(nullable = false)
  public String nombre;

  @Column(nullable = false)
  public String direccion;

  @JsonIgnore
  @Column(nullable = false)
  public String claveHash;

  @Column(nullable = false)
  public String rol = "CLIENTE";
}
