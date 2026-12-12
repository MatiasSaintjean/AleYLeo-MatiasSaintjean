package cl.aleyleo.service;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.model.Usuario;
import cl.aleyleo.repository.UsuarioRepository;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
  private final UsuarioRepository usuarios;
  private final PasswordEncoder passwords;
  private final JwtEncoder jwt;

  public AuthService(UsuarioRepository usuarios, PasswordEncoder passwords, JwtEncoder jwt) {
    this.usuarios = usuarios;
    this.passwords = passwords;
    this.jwt = jwt;
  }

  @Transactional
  public Map<String, Object> registrar(Registro datos) {
    String email = datos.email().trim().toLowerCase(Locale.ROOT);
    if (usuarios.existsByEmail(email))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo ya registrado");
    Usuario u = new Usuario();
    u.email = email;
    u.nombre = datos.nombre().trim();
    u.direccion = datos.direccion().trim();
    u.claveHash = passwords.encode(datos.clave());
    usuarios.save(u);
    return respuesta(u);
  }

  public Map<String, Object> login(Login datos) {
    Usuario u = usuarios.findByEmail(datos.email().trim().toLowerCase(Locale.ROOT)).orElse(null);
    if (u == null || !passwords.matches(datos.clave(), u.claveHash))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
    return respuesta(u);
  }

  private Map<String, Object> respuesta(Usuario u) {
    Instant ahora = Instant.now();
    var claims =
        JwtClaimsSet.builder()
            .issuer("ale-y-leo")
            .subject(u.email)
            .issuedAt(ahora)
            .expiresAt(ahora.plusSeconds(3600))
            .claim("roles", List.of(u.rol))
            .build();
    String token =
        jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    return Map.of("token", token, "tipo", "Bearer", "expiraEnSegundos", 3600, "usuario", u);
  }
}
