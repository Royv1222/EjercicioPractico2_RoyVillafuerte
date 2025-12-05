/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.config;

import Caso.domain.Usuario;
import Caso.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new PlainTextPasswordEncoder();
  }

  @Bean
  public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
    return username -> {
      Usuario u = usuarioRepository.findByEmailIgnoreCase(username)
          .orElseThrow(() -> new UsernameNotFoundException("No existe usuario con email: " + username));

      String roleName = (u.getRol() != null && u.getRol().getNombre() != null)
          ? u.getRol().getNombre().trim().toUpperCase()
          : "ESTUDIANTE";

      List<SimpleGrantedAuthority> auth = List.of(new SimpleGrantedAuthority("ROLE_" + roleName));

      return User.withUsername(u.getEmail())
          .password(u.getPassword())
          .authorities(auth)
          .disabled(!u.isActivo())
          .build();
    };
  }

@Bean
public DaoAuthenticationProvider authProvider(UserDetailsService uds, PasswordEncoder encoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
    provider.setPasswordEncoder(encoder);
    return provider;
}

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/login", "/estilos/**", "/imagenes/**").permitAll()
        .requestMatchers("/usuarios/**", "/roles/**").hasRole("ADMIN")
        .requestMatchers("/profesor/**").hasRole("PROFESOR")
        .requestMatchers("/consultas/**").hasAnyRole("ADMIN", "PROFESOR")
        .requestMatchers("/perfil/**").hasAnyRole("ADMIN", "PROFESOR", "ESTUDIANTE")
        .anyRequest().authenticated()
      )
      .formLogin(form -> form
        .loginPage("/login")
        .loginProcessingUrl("/login")
        .usernameParameter("email")
        .passwordParameter("password")
        .successHandler(new RoleBasedSuccessHandler())
        .failureUrl("/login?error")
        .permitAll()
      )
      .logout(logout -> logout
        .logoutUrl("/logout")
        .logoutSuccessUrl("/login?logout")
        .permitAll()
      )
      .exceptionHandling(ex -> ex
        .accessDeniedPage("/403")
      )
      .httpBasic(Customizer.withDefaults());

    return http.build();
  }
}
