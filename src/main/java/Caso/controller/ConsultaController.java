/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.controller;

import Caso.domain.Usuario;
import Caso.service.RolService;
import Caso.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ConsultaController {

  private final UsuarioService usuarioService;
  private final RolService rolService;

  public ConsultaController(UsuarioService usuarioService, RolService rolService) {
    this.usuarioService = usuarioService;
    this.rolService = rolService;
  }

  @GetMapping("/consultas")
  public String consultas(@RequestParam(required = false) String rol,
                          @RequestParam(required = false) String q,
                          @RequestParam(required = false) String desde,
                          @RequestParam(required = false) String hasta,
                          Model model) {

    model.addAttribute("roles", rolService.listar());

    List<Usuario> resultado = null;

    // Si viene rol -> consulta #1
    if (rol != null && !rol.isBlank()) {
      resultado = usuarioService.buscarPorRol(rol.trim().toUpperCase());
      model.addAttribute("tipo", "Usuarios por rol: " + rol);
    }

    // Si viene rango -> consulta #2
    if (desde != null && !desde.isBlank() && hasta != null && !hasta.isBlank()) {
      LocalDate d1 = LocalDate.parse(desde);
      LocalDate d2 = LocalDate.parse(hasta);
      LocalDateTime i = d1.atStartOfDay();
      LocalDateTime f = d2.atTime(23, 59, 59);
      resultado = usuarioService.buscarPorRango(i, f);
      model.addAttribute("tipo", "Usuarios por rango: " + desde + " a " + hasta);
    }

    // Si viene q -> consulta #3
    if (q != null && !q.isBlank()) {
      resultado = usuarioService.buscarPorTermino(q.trim());
      model.addAttribute("tipo", "Búsqueda por término: " + q);
    }

    model.addAttribute("resultado", resultado);
    return "consultas/consultas";
  }
}
