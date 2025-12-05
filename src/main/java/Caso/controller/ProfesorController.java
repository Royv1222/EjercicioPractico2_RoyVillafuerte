/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.controller;

import Caso.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfesorController {

  private final UsuarioService usuarioService;

  public ProfesorController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @GetMapping("/profesor/reportes")
  public String reportes(Model model) {
    model.addAttribute("activos", usuarioService.contarActivos());
    model.addAttribute("inactivos", usuarioService.contarInactivos());
    return "profesor/reportes";
  }
}
