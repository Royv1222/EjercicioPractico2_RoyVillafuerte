/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.repository;

import Caso.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Optional<Usuario> findByEmailIgnoreCase(String email);
  boolean existsByEmailIgnoreCase(String email);

  // (1) Buscar usuarios por rol
  List<Usuario> findByRolNombre(String nombreRol);

  // (2) Buscar usuarios creados en rango de fechas
  List<Usuario> findByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);

  // (3) Buscar por coincidencia parcial en correo o nombre/apellido
  @Query("""
    SELECT u FROM Usuario u
    WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :term, '%'))
       OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :term, '%'))
       OR LOWER(u.apellido) LIKE LOWER(CONCAT('%', :term, '%'))
  """)
  List<Usuario> buscarPorTermino(@Param("term") String term);

  // Extra útiles
  long countByActivoTrue();
  long countByActivoFalse();
  List<Usuario> findAllByOrderByFechaCreacionDesc();
}
