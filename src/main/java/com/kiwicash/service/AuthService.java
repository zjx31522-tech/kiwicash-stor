// src/main/java/com/kiwicash/service/AuthService.java
package com.kiwicash.service;

import com.kiwicash.dto.LoginRequest;
import com.kiwicash.dto.RegistroRequest;
import com.kiwicash.model.Usuario;
import com.kiwicash.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public Usuario registrarUsuario(RegistroRequest request) {
        // Verificar si el email ya existe
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        
        // Crear nuevo usuario
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);
        
        return usuarioRepository.save(usuario);
    }
    
    public Usuario autenticarUsuario(LoginRequest request) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailAndActivoTrue(request.getEmail());
        
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
                return usuario;
            }
        }
        
        throw new RuntimeException("Credenciales inválidas");
    }
    
    public boolean verificarPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    public String encriptarPassword(String password) {
        return passwordEncoder.encode(password);
    }
}