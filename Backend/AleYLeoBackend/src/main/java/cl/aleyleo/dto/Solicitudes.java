package cl.aleyleo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class Solicitudes {
  public record Registro(
      @NotBlank @Email @Size(max = 150) String email,
      @NotBlank @Size(min = 2, max = 100) String nombre,
      @NotBlank @Size(min = 5, max = 250) String direccion,
      @NotBlank @Size(min = 8, max = 72) String clave) {}

  public record Login(@NotBlank @Email String email, @NotBlank String clave) {}

  public record CategoriaDatos(@NotBlank @Size(min = 3, max = 100) String nombre) {}

  public record ProductoDatos(
      @NotBlank @Size(min = 3, max = 150) String nombre,
      @NotBlank @Size(max = 2000) String descripcion,
      @NotBlank @Size(max = 150) String material,
      @Min(1) @Max(10000000) long precio,
      @Min(0) @Max(999) int stock,
      @NotNull @Positive Long categoriaId,
      @NotBlank @Pattern(regexp = "vasija|taza|tapiz|bolso|aros|collar") String imagen) {}

  public record Linea(@NotNull @Positive Long productoId, @Min(1) @Max(999) int cantidad) {}

  public record Compra(
      @NotBlank @Size(min = 5, max = 250) String direccion,
      @AssertTrue(message = "Debe confirmar el pago simulado") boolean pagoSimulado,
      @NotEmpty @Size(max = 100) List<@Valid Linea> items) {}

  public record Estado(@Pattern(regexp = "EN_PREPARACION|FINALIZADO") @NotNull String estado) {}
}
