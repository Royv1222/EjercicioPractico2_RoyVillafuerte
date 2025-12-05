/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.controller;

import Caso.domain.Usuario;
import Caso.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PerfilController {

  private final UsuarioService usuarioService;

  public PerfilController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @GetMapping("/perfil")
  public String perfil(Authentication auth, Model model) {
    Usuario u = usuarioService.buscarPorEmail(auth.getName());
    model.addAttribute("usuario", u);
    return "perfil/perfil";
    }
}
