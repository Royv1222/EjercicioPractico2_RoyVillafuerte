/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.service.impl;

import Caso.domain.Rol;
import Caso.domain.Usuario;
import Caso.repository.RolRepository;
import Caso.repository.UsuarioRepository;
import Caso.service.UsuarioService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

  private final UsuarioRepository usuarioRepository;
  private final RolRepository rolRepository;

  public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository) {
    this.usuarioRepository = usuarioRepository;
    this.rolRepository = rolRepository;
  }

  @Override
  public List<Usuario> listar() {
    return usuarioRepository.findAll();
  }

  @Override
  public List<Usuario> listarOrdenadosPorFechaDesc() {
    return usuarioRepository.findAllByOrderByFechaCreacionDesc();
  }

  @Override
  public Usuario buscarPorId(Long id) {
    return usuarioRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con id=" + id));
  }

  @Override
  @Transactional
  public Usuario crear(Usuario usuario) {
    validarBasico(usuario, true);

    if (usuarioRepository.existsByEmailIgnoreCase(usuario.getEmail())) {
      throw new IllegalArgumentException("El email ya está registrado");
    }

    Rol rol = rolRepository.findById(usuario.getRol().getId())
        .orElseThrow(() -> new IllegalArgumentException("Rol inválido"));

    usuario.setRol(rol);

    try {
      return usuarioRepository.save(usuario);
    } catch (DataIntegrityViolationException ex) {
      throw new IllegalArgumentException("No se pudo guardar: email duplicado u otra restricción");
    }
  }

  @Override
  @Transactional
  public Usuario actualizar(Long id, Usuario datos, boolean actualizarPassword) {
    Usuario existente = buscarPorId(id);

    if (datos.getNombre() == null || datos.getNombre().trim().isEmpty()) {
      throw new IllegalArgumentException("Nombre es obligatorio");
    }
    if (datos.getApellido() == null || datos.getApellido().trim().isEmpty()) {
      throw new IllegalArgumentException("Apellido es obligatorio");
    }
    if (datos.getEmail() == null || datos.getEmail().trim().isEmpty()) {
      throw new IllegalArgumentException("Email es obligatorio");
    }

    String emailNuevo = datos.getEmail().trim();
    if (!existente.getEmail().equalsIgnoreCase(emailNuevo)
        && usuarioRepository.existsByEmailIgnoreCase(emailNuevo)) {
      throw new IllegalArgumentException("El email ya está registrado");
    }

    existente.setNombre(datos.getNombre().trim());
    existente.setApellido(datos.getApellido().trim());
    existente.setEmail(emailNuevo);
    existente.setActivo(datos.isActivo());

    if (datos.getRol() == null || datos.getRol().getId() == null) {
      throw new IllegalArgumentException("Debe seleccionar un rol");
    }
    Rol rol = rolRepository.findById(datos.getRol().getId())
        .orElseThrow(() -> new IllegalArgumentException("Rol inválido"));
    existente.setRol(rol);

    if (actualizarPassword) {
      if (datos.getPassword() == null || datos.getPassword().isBlank()) {
        throw new IllegalArgumentException("Password no puede estar vacío");
      }
      existente.setPassword(datos.getPassword());
    }

    return usuarioRepository.save(existente);
  }

  @Override
  @Transactional
  public void eliminar(Long id) {
    usuarioRepository.deleteById(id);
  }

  @Override
  public Usuario buscarPorEmail(String email) {
    return usuarioRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new IllegalArgumentException("No existe usuario para email=" + email));
  }

  @Override
  public List<Usuario> buscarPorRol(String rolNombre) {
    return usuarioRepository.findByRolNombre(rolNombre);
  }

  @Override
  public List<Usuario> buscarPorRango(LocalDateTime inicio, LocalDateTime fin) {
    return usuarioRepository.findByFechaCreacionBetween(inicio, fin);
  }

  @Override
  public List<Usuario> buscarPorTermino(String term) {
    return usuarioRepository.buscarPorTermino(term == null ? "" : term.trim());
  }

  @Override
  public long contarActivos() {
    return usuarioRepository.countByActivoTrue();
  }

  @Override
  public long contarInactivos() {
    return usuarioRepository.countByActivoFalse();
  }

  private void validarBasico(Usuario u, boolean requierePassword) {
    if (u.getNombre() == null || u.getNombre().trim().isEmpty()) {
      throw new IllegalArgumentException("Nombre es obligatorio");
    }
    if (u.getApellido() == null || u.getApellido().trim().isEmpty()) {
      throw new IllegalArgumentException("Apellido es obligatorio");
    }
    if (u.getEmail() == null || u.getEmail().trim().isEmpty()) {
      throw new IllegalArgumentException("Email es obligatorio");
    }
    if (requierePassword && (u.getPassword() == null || u.getPassword().isBlank())) {
      throw new IllegalArgumentException("Password es obligatorio");
    }
    if (u.getRol() == null || u.getRol().getId() == null) {
      throw new IllegalArgumentException("Debe seleccionar un rol");
    }
  }
}
