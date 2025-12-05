/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Caso.config;

import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Porque la BD guarda contraseñas en texto plano
 */
public class PlainTextPasswordEncoder implements PasswordEncoder {
  @Override public String encode(CharSequence rawPassword) { return rawPassword.toString(); }
  @Override public boolean matches(CharSequence rawPassword, String encodedPassword) {
    return encodedPassword != null && encodedPassword.equals(rawPassword.toString());
  }
}
