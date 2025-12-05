/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.service;

import Caso.domain.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public interface UsuarioService {
  List<Usuario> listar();
  List<Usuario> listarOrdenadosPorFechaDesc();
  Usuario buscarPorId(Long id);

  Usuario crear(Usuario usuario);
  Usuario actualizar(Long id, Usuario datos, boolean actualizarPassword);

  void eliminar(Long id);

  Usuario buscarPorEmail(String email);

  // Consultas
  List<Usuario> buscarPorRol(String rolNombre);
  List<Usuario> buscarPorRango(LocalDateTime inicio, LocalDateTime fin);
  List<Usuario> buscarPorTermino(String term);
  long contarActivos();
  long contarInactivos();
}