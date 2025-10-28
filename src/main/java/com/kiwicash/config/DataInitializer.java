package com.kiwicash.config;

import com.kiwicash.model.Producto;
import com.kiwicash.model.Usuario;
import com.kiwicash.repository.ProductoRepository;
import com.kiwicash.repository.UsuarioRepository;
import com.kiwicash.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    
    @Bean
    CommandLineRunner initDatabase(ProductoRepository productoRepository, 
                                 UsuarioRepository usuarioRepository,
                                 AuthService authService) {
        return args -> {
            // Verificar si ya existen usuarios
            if (usuarioRepository.count() == 0) {
                System.out.println("=== INICIALIZANDO BASE DE DATOS ===");
                
                // Crear usuario administrador
                Usuario admin = new Usuario();
                admin.setNombre("Admin");
                admin.setApellido("Kiwicash");
                admin.setEmail("admin@kiwicash.cr");
                admin.setPassword(authService.encriptarPassword("admin123"));
                admin.setTelefono("+51 999 999 999");
                admin.setDireccion("Ica, Peru");
                admin.setRol("ADMIN");
                admin.setActivo(true);
                
                usuarioRepository.save(admin);
                System.out.println("✅ Usuario administrador creado: admin@kiwicash.cr / admin123");
                
                // Crear usuario de prueba
                Usuario cliente = new Usuario();
                cliente.setNombre("Juan");
                cliente.setApellido("Pérez");
                cliente.setEmail("cliente@kiwicash.cr");
                cliente.setPassword(authService.encriptarPassword("cliente123"));
                cliente.setTelefono("+51 888 888 888");
                cliente.setDireccion("Lima, Peru");
                cliente.setRol("CLIENTE");
                cliente.setActivo(true);
                
                usuarioRepository.save(cliente);
                System.out.println("✅ Usuario cliente creado: cliente@kiwicash.cr / cliente123");
            } else {
                System.out.println("=== USUARIOS YA EXISTEN EN LA BASE DE DATOS ===");
            }
        };
    }
}