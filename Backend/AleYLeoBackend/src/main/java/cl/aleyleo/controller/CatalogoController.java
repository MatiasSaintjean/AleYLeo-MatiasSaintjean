package cl.aleyleo.controller;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.model.*;
import cl.aleyleo.service.CatalogoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogoController {
  private final CatalogoService service;

  public CatalogoController(CatalogoService s) {
    service = s;
  }

  @GetMapping("/productos")
  public List<Producto> productos() {
    return service.productos();
  }

  @GetMapping("/productos/{id}")
  public Producto producto(@PathVariable long id) {
    return service.producto(id);
  }

  @GetMapping("/categorias")
  public List<Categoria> categorias() {
    return service.categorias();
  }

  @PostMapping("/admin/productos")
  @ResponseStatus(HttpStatus.CREATED)
  public Producto crear(@Valid @RequestBody ProductoDatos d) {
    return service.guardar(null, d);
  }

  @PutMapping("/admin/productos/{id}")
  public Producto editar(@PathVariable long id, @Valid @RequestBody ProductoDatos d) {
    return service.guardar(id, d);
  }

  @DeleteMapping("/admin/productos/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void borrar(@PathVariable long id) {
    service.eliminar(id);
  }

  @PostMapping("/admin/categorias")
  @ResponseStatus(HttpStatus.CREATED)
  public Categoria crearCategoria(@Valid @RequestBody CategoriaDatos d) {
    return service.categoria(null, d);
  }

  @PutMapping("/admin/categorias/{id}")
  public Categoria editarCategoria(@PathVariable long id, @Valid @RequestBody CategoriaDatos d) {
    return service.categoria(id, d);
  }

  @DeleteMapping("/admin/categorias/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void borrarCategoria(@PathVariable long id) {
    service.eliminarCategoria(id);
  }
}
