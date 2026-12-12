package cl.aleyleo.service;

import static org.springframework.http.HttpStatus.*;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.model.*;
import cl.aleyleo.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoService {
  private final ProductoRepository productos;
  private final CategoriaRepository categorias;

  public CatalogoService(ProductoRepository p, CategoriaRepository c) {
    productos = p;
    categorias = c;
  }

  public List<Producto> productos() {
    return productos.findByActivoTrueOrderByIdAsc();
  }

  public Producto producto(long id) {
    return productos
        .findById(id)
        .filter(p -> p.activo)
        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no disponible"));
  }

  public List<Categoria> categorias() {
    return categorias.findAll();
  }

  @Transactional
  public Producto guardar(Long id, ProductoDatos d) {
    Producto p =
        id == null
            ? new Producto()
            : productos
                .bloquear(id)
                .orElseThrow(
                    () -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado"));
    p.categoria =
        categorias
            .findById(d.categoriaId())
            .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Categoría no encontrada"));
    p.nombre = d.nombre().trim();
    p.descripcion = d.descripcion().trim();
    p.material = d.material().trim();
    p.precio = d.precio();
    p.stock = d.stock();
    p.imagen = d.imagen();
    return productos.save(p);
  }

  @Transactional
  public void eliminar(long id) {
    Producto p =
        productos
            .bloquear(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado"));
    p.activo = false;
  }

  @Transactional
  public Categoria categoria(Long id, CategoriaDatos d) {
    Categoria c =
        id == null
            ? new Categoria()
            : categorias
                .findById(id)
                .orElseThrow(
                    () -> new ResponseStatusException(NOT_FOUND, "Categoría no encontrada"));
    if ((c.nombre == null || !c.nombre.equalsIgnoreCase(d.nombre().trim()))
        && categorias.existsByNombreIgnoreCase(d.nombre().trim()))
      throw new ResponseStatusException(CONFLICT, "La categoría ya existe");
    c.nombre = d.nombre().trim();
    return categorias.save(c);
  }

  @Transactional
  public void eliminarCategoria(long id) {
    if (!categorias.existsById(id))
      throw new ResponseStatusException(NOT_FOUND, "Categoría no encontrada");
    if (productos.countByCategoriaId(id) > 0)
      throw new ResponseStatusException(CONFLICT, "La categoría tiene productos asociados");
    categorias.deleteById(id);
  }
}
