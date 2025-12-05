/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.service.impl;

import Caso.domain.Rol;
import Caso.repository.RolRepository;
import Caso.service.RolService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RolServiceImpl implements RolService {

  private final RolRepository rolRepository;

  public RolServiceImpl(RolRepository rolRepository) {
    this.rolRepository = rolRepository;
  }

  @Override
  public List<Rol> listar() {
    return rolRepository.findAll();
  }

  @Override
  public Rol buscarPorId(Long id) {
    return rolRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado con id=" + id));
  }

  @Override
  @Transactional
  public Rol guardar(Rol rol) {
    if (rol.getNombre() == null || rol.getNombre().trim().isEmpty()) {
      throw new IllegalArgumentException("El nombre del rol es obligatorio");
    }
    rol.setNombre(rol.getNombre().trim().toUpperCase());
    return rolRepository.save(rol);
  }

  @Override
  @Transactional
  public void eliminar(Long id) {
    rolRepository.deleteById(id);
  }

  @Override
  public boolean existeNombre(String nombre) {
    if (nombre == null) return false;
    return rolRepository.existsByNombre(nombre.trim().toUpperCase());
  }
}
