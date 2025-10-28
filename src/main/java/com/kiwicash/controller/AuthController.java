package com.kiwicash.controller;

import com.kiwicash.dto.LoginRequest;
import com.kiwicash.dto.RegistroRequest;
import com.kiwicash.model.Usuario;
import com.kiwicash.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        model.addAttribute("titulo", "Iniciar Sesión - Kiwicash");
        return "auth/login";
    }
    
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginRequest loginRequest,
                       BindingResult result,
                       HttpSession session,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Iniciar Sesión - Kiwicash");
            return "auth/login";
        }
        
        try {
            Usuario usuario = authService.autenticarUsuario(loginRequest);
            session.setAttribute("usuario", usuario);
            
            // Redirigir según el rol
            if ("ADMIN".equals(usuario.getRol())) {
                redirectAttributes.addFlashAttribute("success", "¡Bienvenido Administrador " + usuario.getNombre() + "!");
                return "redirect:/admin";
            } else {
                redirectAttributes.addFlashAttribute("success", "¡Bienvenido " + usuario.getNombre() + "!");
                return "redirect:/";
            }
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("titulo", "Iniciar Sesión - Kiwicash");
            return "auth/login";
        }
    }
    
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("registroRequest", new RegistroRequest());
        model.addAttribute("titulo", "Registrarse - Kiwicash");
        return "auth/registro";
    }
    
    @PostMapping("/registro")
    public String registro(@Valid @ModelAttribute RegistroRequest registroRequest,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Registrarse - Kiwicash");
            return "auth/registro";
        }
        
        try {
            Usuario usuario = authService.registrarUsuario(registroRequest);
            redirectAttributes.addFlashAttribute("success", 
                "¡Registro exitoso! Ahora puedes iniciar sesión.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("titulo", "Registrarse - Kiwicash");
            return "auth/registro";
        }
    }
    
    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "¡Has cerrado sesión correctamente!");
        return "redirect:/";
    }
    
    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuario", usuario);
        model.addAttribute("titulo", "Mi Perfil - Kiwicash");
        return "auth/perfil";
    }
}