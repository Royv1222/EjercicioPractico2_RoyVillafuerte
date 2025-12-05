/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.controller;

import Caso.domain.Rol;
import Caso.service.RolService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/roles")
public class RolController {

  private final RolService rolService;

  public RolController(RolService rolService) {
    this.rolService = rolService;
  }

  @GetMapping
  public String lista(Model model) {
    model.addAttribute("roles", rolService.listar());
    return "roles/lista";
  }

  @GetMapping("/nuevo")
  public String nuevo(Model model) {
    model.addAttribute("rol", new Rol());
    model.addAttribute("modo", "crear");
    return "roles/form";
  }

  @PostMapping
  public String crear(@ModelAttribute Rol rol, RedirectAttributes ra, Model model) {
    try {
      if (rolService.existeNombre(rol.getNombre())) {
        throw new IllegalArgumentException("Ya existe un rol con ese nombre");
      }
      rolService.guardar(rol);
      ra.addFlashAttribute("ok", "Rol creado");
      return "redirect:/roles";
    } catch (Exception e) {
      model.addAttribute("error", e.getMessage());
      model.addAttribute("modo", "crear");
      return "roles/form";
    }
  }

  @GetMapping("/{id}/editar")
  public String editar(@PathVariable Long id, Model model) {
    model.addAttribute("rol", rolService.buscarPorId(id));
    model.addAttribute("modo", "editar");
    return "roles/form";
  }

  @PostMapping("/{id}")
  public String actualizar(@PathVariable Long id, @ModelAttribute Rol rol,
                           RedirectAttributes ra, Model model) {
    try {
      rol.setId(id);
      rolService.guardar(rol);
      ra.addFlashAttribute("ok", "Rol actualizado");
      return "redirect:/roles";
    } catch (Exception e) {
      model.addAttribute("error", e.getMessage());
      model.addAttribute("modo", "editar");
      rol.setId(id);
      return "roles/form";
    }
  }

  @PostMapping("/{id}/eliminar")
  public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
    try {
      rolService.eliminar(id);
      ra.addFlashAttribute("ok", "Rol eliminado");
    } catch (DataIntegrityViolationException ex) {
      ra.addFlashAttribute("error", "No se puede eliminar: hay usuarios asociados a este rol");
    }
    return "redirect:/roles";
  }
}
