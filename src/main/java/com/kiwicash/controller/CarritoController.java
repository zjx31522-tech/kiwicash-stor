package com.kiwicash.controller;

import com.kiwicash.model.Carrito;
import com.kiwicash.model.Producto;
import com.kiwicash.model.Usuario;
import com.kiwicash.service.FirebaseProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    @Autowired
    private FirebaseProductoService firebaseProductoService;

    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        Carrito carrito = obtenerCarrito(session);
        model.addAttribute("carrito", carrito);
        model.addAttribute("titulo", "Mi Carrito - Kiwicash");
        return "carrito";
    }

    @PostMapping("/agregar")
@ResponseBody
public ResponseEntity<Map<String, Object>> agregarAlCarrito(@RequestParam String productoId, 
                         @RequestParam(defaultValue = "1") int cantidad,
                         HttpSession session) {
    Map<String, Object> response = new HashMap<>();
    
    try {
        Producto producto = firebaseProductoService.getProducto(productoId);
        
        if (producto == null) {
            response.put("success", false);
            response.put("message", "Producto no encontrado");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Validar stock
        if (producto.getStock() <= 0) {
            response.put("success", false);
            response.put("message", "Producto agotado");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (cantidad > producto.getStock()) {
            response.put("success", false);
            response.put("message", "No hay suficiente stock. Máximo disponible: " + producto.getStock());
            return ResponseEntity.badRequest().body(response);
        }
        
        Carrito carrito = obtenerCarrito(session);
        carrito.agregarItem(producto, cantidad);
        
        session.setAttribute("carrito", carrito);
        
        response.put("success", true);
        response.put("message", "Producto agregado al carrito");
        response.put("totalItems", carrito.getTotalItems());
        response.put("nuevoTotal", carrito.getTotal());
        
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        response.put("success", false);
        response.put("message", "Error al agregar producto: " + e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}   

    @PostMapping("/actualizar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> actualizarCantidad(@RequestParam String productoId,
                                                                 @RequestParam int cantidad,
                                                                 HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Carrito carrito = obtenerCarrito(session);
            Producto producto = firebaseProductoService.getProducto(productoId);
            
            if (producto == null) {
                response.put("success", false);
                response.put("message", "Producto no encontrado");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Validar stock máximo
            if (cantidad > producto.getStock()) {
                response.put("success", false);
                response.put("message", "No hay suficiente stock. Máximo disponible: " + producto.getStock());
                response.put("maxStock", producto.getStock());
                return ResponseEntity.badRequest().body(response);
            }
            
            // Validar cantidad mínima
            if (cantidad <= 0) {
                carrito.eliminarItem(productoId);
                response.put("success", true);
                response.put("action", "removed");
            } else {
                carrito.actualizarCantidad(productoId, cantidad);
                response.put("success", true);
                response.put("action", "updated");
            }
            
            // Calcular nuevos totales
            double nuevoSubtotal = carrito.calcularSubtotal(productoId);
            double nuevoTotal = carrito.getTotal();
            int totalItems = carrito.getTotalItems();
            
            response.put("nuevoSubtotal", nuevoSubtotal);
            response.put("nuevoTotal", nuevoTotal);
            response.put("totalItems", totalItems);
            
            session.setAttribute("carrito", carrito);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al actualizar la cantidad: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/eliminar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarDelCarrito(@RequestParam String productoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Carrito carrito = obtenerCarrito(session);
            carrito.eliminarItem(productoId);
            
            double nuevoTotal = carrito.getTotal();
            int totalItems = carrito.getTotalItems();
            
            response.put("success", true);
            response.put("nuevoTotal", nuevoTotal);
            response.put("totalItems", totalItems);
            response.put("message", "Producto eliminado del carrito");
            
            session.setAttribute("carrito", carrito);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al eliminar el producto: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/limpiar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> limpiarCarrito(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            session.removeAttribute("carrito");
            response.put("success", true);
            response.put("message", "Carrito limpiado correctamente");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al limpiar el carrito: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        Carrito carrito = (Carrito) session.getAttribute("carrito");
        
        if (usuario == null) {
            return "redirect:/login";
        }
        
        if (carrito == null || carrito.isEmpty()) {
            return "redirect:/carrito";
        }
        
        return "redirect:/pago/procesar";
    }

    private Carrito obtenerCarrito(HttpSession session) {
        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new Carrito();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }
}