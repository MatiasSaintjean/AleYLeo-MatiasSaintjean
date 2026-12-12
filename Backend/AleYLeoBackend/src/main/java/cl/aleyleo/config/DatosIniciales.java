package cl.aleyleo.config;

import cl.aleyleo.model.*;
import cl.aleyleo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatosIniciales implements CommandLineRunner {
  private final UsuarioRepository usuarios;
  private final CategoriaRepository categorias;
  private final ProductoRepository productos;
  private final PasswordEncoder encoder;

  public DatosIniciales(
      UsuarioRepository u, CategoriaRepository c, ProductoRepository p, PasswordEncoder e) {
    usuarios = u;
    categorias = c;
    productos = p;
    encoder = e;
  }

  @Override
  @Transactional
  public void run(String... args) {
    usuario("admin@aleyleo.test", "Administración demo", "Admin123!", "ADMIN");
    usuario("cliente@aleyleo.test", "Cliente demo", "Cliente123!", "CLIENTE");
    if (categorias.count() == 0) {
      Categoria ceramica = categoria("Cerámica"),
          textiles = categoria("Textiles"),
          accesorios = categoria("Accesorios");
      producto(
          "Vasija Tierra",
          "Pieza decorativa modelada a mano",
          "Arcilla cocida",
          18000,
          8,
          ceramica,
          "vasija");
      producto(
          "Taza Amanecer",
          "Taza artesanal para tus mañanas",
          "Cerámica esmaltada",
          12000,
          12,
          ceramica,
          "taza");
      producto(
          "Tapiz Raíces",
          "Tejido decorativo de tonos naturales",
          "Algodón y madera",
          26000,
          5,
          textiles,
          "tapiz");
      producto(
          "Bolso Trama",
          "Bolso tejido liviano y reutilizable",
          "Hilo de algodón",
          22000,
          7,
          textiles,
          "bolso");
      producto(
          "Aros Semilla",
          "Accesorio inspirado en la naturaleza",
          "Madera y acero",
          8000,
          15,
          accesorios,
          "aros");
      producto(
          "Collar Origen",
          "Collar con pieza central artesanal",
          "Cerámica y algodón",
          14000,
          6,
          accesorios,
          "collar");
    }
  }

  private void usuario(String email, String nombre, String clave, String rol) {
    if (usuarios.existsByEmail(email)) return;
    Usuario u = new Usuario();
    u.email = email;
    u.nombre = nombre;
    u.direccion = "Calle Ficticia 123";
    u.claveHash = encoder.encode(clave);
    u.rol = rol;
    usuarios.save(u);
  }

  private Categoria categoria(String nombre) {
    Categoria c = new Categoria();
    c.nombre = nombre;
    return categorias.save(c);
  }

  private void producto(
      String n, String d, String m, long precio, int stock, Categoria c, String imagen) {
    Producto p = new Producto();
    p.nombre = n;
    p.descripcion = d;
    p.material = m;
    p.precio = precio;
    p.stock = stock;
    p.categoria = c;
    p.imagen = imagen;
    productos.save(p);
  }
}
