package com.kiwicash.controller;

import com.kiwicash.model.Carrito;
import com.kiwicash.model.Pedido;
import com.kiwicash.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/pago")
public class PagoController {

    @GetMapping("/procesar")
    public String mostrarMetodosPago(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        Carrito carrito = (Carrito) session.getAttribute("carrito");
        
        if (usuario == null) {
            return "redirect:/login";
        }
        
        if (carrito == null || carrito.isEmpty()) {
            return "redirect:/carrito";
        }
        
        model.addAttribute("carrito", carrito);
        model.addAttribute("usuario", usuario);
        model.addAttribute("titulo", "Métodos de Pago - Kiwicash");
        return "pago/metodos-pago";
    }

    @PostMapping("/procesar")
    @ResponseBody
    public Map<String, Object> procesarPago(@RequestParam String metodoPago,
                                          @RequestParam String datosTarjeta,
                                          HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            Carrito carrito = (Carrito) session.getAttribute("carrito");
            
            if (usuario == null || carrito == null || carrito.isEmpty()) {
                response.put("success", false);
                response.put("message", "Sesión inválida o carrito vacío");
                return response;
            }
            
            // Simular procesamiento de pago
            boolean pagoExitoso = simularProcesamientoPago(metodoPago, datosTarjeta, carrito.getTotal());
            
            if (pagoExitoso) {
                // Crear pedido
                Pedido pedido = new Pedido();
                pedido.setId(UUID.randomUUID().toString());
                pedido.setUsuarioId(usuario.getId());
                pedido.setItems(carrito.getItems());
                pedido.setTotal(carrito.getTotal());
                pedido.setMetodoPago(metodoPago);
                pedido.setEstado("COMPLETADO");
                pedido.setFechaCreacion(LocalDateTime.now());
                
                // Guardar pedido en Firebase (se implementará después)
                // firebasePedidoService.savePedido(pedido);
                
                // Limpiar carrito
                session.removeAttribute("carrito");
                
                response.put("success", true);
                response.put("pedidoId", pedido.getId());
                response.put("message", "¡Pago procesado exitosamente!");
            } else {
                response.put("success", false);
                response.put("message", "Error en el procesamiento del pago");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        
        return response;
    }

    private boolean simularProcesamientoPago(String metodoPago, String datosTarjeta, double total) {
        // Simular procesamiento de pago
        try {
            Thread.sleep(2000); // Simular delay de procesamiento
            
            // Simular éxito en el 95% de los casos
            return Math.random() > 0.05;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @GetMapping("/completado")
    public String pagoCompletado(@RequestParam String pedidoId, Model model) {
        model.addAttribute("pedidoId", pedidoId);
        model.addAttribute("titulo", "Pago Completado - Kiwicash");
        return "pago/completado";
    }

    @GetMapping("/fallido")
    public String pagoFallido(Model model) {
        model.addAttribute("titulo", "Pago Fallido - Kiwicash");
        return "pago/fallido";
    }
}