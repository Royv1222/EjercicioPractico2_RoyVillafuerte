/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.controller;

import Caso.domain.Rol;
import Caso.domain.Usuario;
import Caso.service.RolService;
import Caso.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

  private final UsuarioService usuarioService;
  private final RolService rolService;

  public UsuarioController(UsuarioService usuarioService, RolService rolService) {
    this.usuarioService = usuarioService;
    this.rolService = rolService;
  }

  @GetMapping
  public String lista(Model model) {
    model.addAttribute("usuarios", usuarioService.listarOrdenadosPorFechaDesc());
    return "usuarios/lista";
  }

  @GetMapping("/nuevo")
  public String nuevo(Model model) {
    model.addAttribute("usuario", new Usuario());
    model.addAttribute("roles", rolService.listar());
    model.addAttribute("modo", "crear");
    return "usuarios/form";
  }

  @PostMapping
  public String crear(@RequestParam(required = false) Long rolId,
                      @ModelAttribute Usuario usuario,
                      RedirectAttributes ra,
                      Model model) {
    try {
      if (rolId == null) throw new IllegalArgumentException("Debe seleccionar un rol");
      usuario.setRol(new Rol(rolId));
      usuarioService.crear(usuario);
      ra.addFlashAttribute("ok", "Usuario creado correctamente");
      return "redirect:/usuarios";
    } catch (Exception e) {
      model.addAttribute("error", e.getMessage());
      model.addAttribute("roles", rolService.listar());
      model.addAttribute("modo", "crear");
      return "usuarios/form";
    }
  }

  @GetMapping("/{id}")
  public String detalle(@PathVariable Long id, Model model) {
    model.addAttribute("usuario", usuarioService.buscarPorId(id));
    return "usuarios/detalle";
  }

  @GetMapping("/{id}/editar")
  public String editar(@PathVariable Long id, Model model) {
    model.addAttribute("usuario", usuarioService.buscarPorId(id));
    model.addAttribute("roles", rolService.listar());
    model.addAttribute("modo", "editar");
    return "usuarios/form";
  }

  @PostMapping("/{id}")
  public String actualizar(@PathVariable Long id,
                           @RequestParam(required = false) Long rolId,
                           @RequestParam(required = false, defaultValue = "false") boolean cambiarPassword,
                           @ModelAttribute Usuario usuario,
                           RedirectAttributes ra,
                           Model model) {
    try {
      if (rolId == null) throw new IllegalArgumentException("Debe seleccionar un rol");
      usuario.setRol(new Rol(rolId));
      usuarioService.actualizar(id, usuario, cambiarPassword);
      ra.addFlashAttribute("ok", "Usuario actualizado correctamente");
      return "redirect:/usuarios";
    } catch (Exception e) {
      model.addAttribute("error", e.getMessage());
      model.addAttribute("roles", rolService.listar());
      model.addAttribute("modo", "editar");
      usuario.setId(id);
      return "usuarios/form";
    }
  }

  @PostMapping("/{id}/eliminar")
  public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
    usuarioService.eliminar(id);
    ra.addFlashAttribute("ok", "Usuario eliminado");
    return "redirect:/usuarios";
  }
}
