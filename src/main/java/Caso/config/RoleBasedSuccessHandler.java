/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

public class RoleBasedSuccessHandler implements AuthenticationSuccessHandler {

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {

    boolean isAdmin = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    boolean isProfesor = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_PROFESOR"));
    boolean isEstudiante = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));

    if (isAdmin) {
      response.sendRedirect(request.getContextPath() + "/usuarios");
    } else if (isProfesor) {
      response.sendRedirect(request.getContextPath() + "/profesor/reportes");
    } else if (isEstudiante) {
      response.sendRedirect(request.getContextPath() + "/perfil");
    } else {
      response.sendRedirect(request.getContextPath() + "/login?error");
    }
  }
}
