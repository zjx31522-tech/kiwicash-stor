package com.kiwicash.config;

import com.kiwicash.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                           HttpServletResponse response, 
                           Object handler) throws Exception {
        
        HttpSession session = request.getSession();
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String requestURI = request.getRequestURI();
        
        // Rutas públicas que no requieren autenticación
        if (requestURI.equals("/") || 
            requestURI.equals("/login") || 
            requestURI.equals("/registro") ||
            requestURI.startsWith("/css/") ||
            requestURI.startsWith("/js/") ||
            requestURI.startsWith("/images/") ||
            requestURI.startsWith("/h2-console/")) {
            return true;
        }
        
        // Rutas que requieren autenticación
        if (requestURI.startsWith("/perfil") || 
            requestURI.startsWith("/carrito") || 
            requestURI.startsWith("/pago")) {
            
            if (usuario == null) {
                response.sendRedirect("/login");
                return false;
            }
        }
        
        // Rutas de administrador
        if (requestURI.startsWith("/admin")) {
            if (usuario == null) {
                response.sendRedirect("/login");
                return false;
            }
            if (!"ADMIN".equals(usuario.getRol())) {
                response.sendRedirect("/");
                return false;
            }
        }
        
        return true;
    }
}