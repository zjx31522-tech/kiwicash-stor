package com.kiwicash.controller;

import com.kiwicash.model.Pedido;
import com.kiwicash.model.Producto;
import com.kiwicash.model.Usuario;
import com.kiwicash.service.FirebaseProductoService;
import com.kiwicash.service.FirebasePedidoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private FirebaseProductoService firebaseProductoService;

    @Autowired
    private FirebasePedidoService firebasePedidoService;

    @GetMapping("")
    public String adminDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            List<Producto> productos = firebaseProductoService.getAllProductos();
            List<Pedido> pedidos = firebasePedidoService.getAllPedidos();
            
            long totalProductos = productos != null ? productos.size() : 0;
            long totalPedidos = pedidos != null ? pedidos.size() : 0;
            double ingresosTotales = pedidos != null ? 
                pedidos.stream().mapToDouble(p -> p.getTotal() != null ? p.getTotal() : 0.0).sum() : 0.0;
            long pedidosPendientes = pedidos != null ? 
                pedidos.stream().filter(p -> "PENDIENTE".equals(p.getEstado())).count() : 0;
            long productosBajoStock = productos != null ? 
                productos.stream().filter(p -> p.getStock() != null && p.getStock() < 5).count() : 0;
            
            model.addAttribute("totalProductos", totalProductos);
            model.addAttribute("totalPedidos", totalPedidos);
            model.addAttribute("ingresosTotales", ingresosTotales);
            model.addAttribute("pedidosPendientes", pedidosPendientes);
            model.addAttribute("productosBajoStock", productosBajoStock);
            
            model.addAttribute("pedidosRecientes", pedidos != null ? 
                pedidos.subList(0, Math.min(pedidos.size(), 5)) : List.of());
            model.addAttribute("productos", productos != null ? 
                productos.subList(0, Math.min(productos.size(), 5)) : List.of());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar datos: " + e.getMessage());
            model.addAttribute("totalProductos", 0);
            model.addAttribute("totalPedidos", 0);
            model.addAttribute("ingresosTotales", 0.0);
            model.addAttribute("pedidosPendientes", 0);
            model.addAttribute("productosBajoStock", 0);
            model.addAttribute("pedidosRecientes", List.of());
            model.addAttribute("productos", List.of());
        }
        
        model.addAttribute("titulo", "Dashboard Admin - Kiwicash");
        return "admin/dashboard";
    }

    @GetMapping("/productos")
    public String gestionProductos(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            List<Producto> productos = firebaseProductoService.getAllProductos();
            model.addAttribute("productos", productos != null ? productos : List.of());
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar productos: " + e.getMessage());
            model.addAttribute("productos", List.of());
        }
        
        model.addAttribute("titulo", "Gestión de Productos - Kiwicash");
        return "admin/productos";
    }

    @GetMapping("/productos/nuevo")
    public String mostrarFormularioProducto(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        model.addAttribute("producto", new Producto());
        model.addAttribute("titulo", "Nuevo Producto - Kiwicash");
        return "admin/form-producto";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto, 
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            // Validar datos del producto
            if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "El nombre del producto es obligatorio");
                return "redirect:/admin/productos/nuevo";
            }

            if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
                redirectAttributes.addFlashAttribute("error", "El precio debe ser mayor a 0");
                return "redirect:/admin/productos/nuevo";
            }

            if (producto.getStock() == null || producto.getStock() < 0) {
                redirectAttributes.addFlashAttribute("error", "El stock no puede ser negativo");
                return "redirect:/admin/productos/nuevo";
            }

            // Si es oferta, validar descuento
            if (Boolean.TRUE.equals(producto.getEsOferta()) && 
                (producto.getDescuento() == null || producto.getDescuento() <= 0)) {
                redirectAttributes.addFlashAttribute("error", "El descuento debe ser mayor a 0 para productos en oferta");
                return "redirect:/admin/productos/nuevo";
            }

            firebaseProductoService.saveProducto(producto);
            redirectAttributes.addFlashAttribute("success", "Producto guardado exitosamente");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar producto: " + e.getMessage());
        }

        return "redirect:/admin/productos";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable String id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            Producto producto = firebaseProductoService.getProducto(id);
            if (producto != null) {
                model.addAttribute("producto", producto);
            } else {
                model.addAttribute("error", "Producto no encontrado");
                return "redirect:/admin/productos";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar producto: " + e.getMessage());
            return "redirect:/admin/productos";
        }
        
        model.addAttribute("titulo", "Editar Producto - Kiwicash");
        return "admin/form-producto";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable String id, 
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            firebaseProductoService.deleteProducto(id);
            redirectAttributes.addFlashAttribute("success", "Producto eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar producto: " + e.getMessage());
        }

        return "redirect:/admin/productos";
    }

    @GetMapping("/pedidos")
    public String gestionPedidos(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            List<Pedido> pedidos = firebasePedidoService.getAllPedidos();
            model.addAttribute("pedidos", pedidos != null ? pedidos : List.of());
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los pedidos: " + e.getMessage());
            model.addAttribute("pedidos", List.of());
        }
        
        model.addAttribute("titulo", "Gestión de Pedidos - Kiwicash");
        return "admin/pedidos";
    }

    @PostMapping("/pedidos/actualizar-estado")
    public String actualizarEstadoPedido(@RequestParam String pedidoId,
                                       @RequestParam String nuevoEstado,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        try {
            firebasePedidoService.actualizarEstadoPedido(pedidoId, nuevoEstado);
            redirectAttributes.addFlashAttribute("success", "Estado del pedido actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
        }

        return "redirect:/admin/pedidos";
    }
}