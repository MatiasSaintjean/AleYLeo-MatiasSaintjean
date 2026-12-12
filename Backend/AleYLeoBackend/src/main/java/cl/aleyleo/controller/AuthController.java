package cl.aleyleo.controller;

import cl.aleyleo.dto.Solicitudes.*;
import cl.aleyleo.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService service;

  public AuthController(AuthService s) {
    service = s;
  }

  @PostMapping("/registro")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> registrar(@Valid @RequestBody Registro r) {
    return service.registrar(r);
  }

  @PostMapping("/login")
  public Map<String, Object> login(@Valid @RequestBody Login r) {
    return service.login(r);
  }
}
