package com.kiwicash.controller;

import com.kiwicash.model.Carrito;
import com.kiwicash.model.Producto;
import com.kiwicash.service.FirebaseProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Controller
public class HomeController {
    
    @Autowired
    private FirebaseProductoService firebaseProductoService;
    
    @ModelAttribute
    public void agregarCarritoAlModelo(HttpSession session, Model model) {
        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new Carrito();
            session.setAttribute("carrito", carrito);
        }
        model.addAttribute("carrito", carrito);
    }
    
    @GetMapping("/")
    public String home(Model model) {
        try {
            System.out.println("🔄 Cargando productos desde Firestore...");
            List<Producto> todosProductos = firebaseProductoService.getAllProductos();
            System.out.println("📦 Productos obtenidos: " + todosProductos.size());
            
            // Debug: mostrar info de cada producto
            for (Producto p : todosProductos) {
                System.out.println("🔍 Producto: " + p.getNombre() + " | ID: " + p.getId() + " | Stock: " + p.getStock());
            }
            
            // Filtrar productos con stock > 0
            List<Producto> productosConStock = todosProductos.stream()
                .filter(p -> p.getStock() != null && p.getStock() > 0)
                .collect(Collectors.toList());
            
            // Ofertas especiales
            List<Producto> ofertasEspeciales = productosConStock.stream()
                .filter(p -> Boolean.TRUE.equals(p.getEsOferta()) && p.getDescuento() != null && p.getDescuento() > 0)
                .limit(8)
                .collect(Collectors.toList());
            
            // Productos destacados
            List<Producto> productosDestacados = productosConStock.stream()
                .limit(8)
                .collect(Collectors.toList());
            
            model.addAttribute("productos", productosDestacados);
            model.addAttribute("ofertas", ofertasEspeciales);
            model.addAttribute("totalProductos", productosConStock.size());
            
            System.out.println("✅ Productos cargados: " + productosDestacados.size());
            System.out.println("🔥 Ofertas cargadas: " + ofertasEspeciales.size());
            
        } catch (ExecutionException | InterruptedException e) {
            System.err.println("❌ Error al cargar productos: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("productos", List.of());
            model.addAttribute("ofertas", List.of());
            model.addAttribute("totalProductos", 0);
            model.addAttribute("error", "Error al cargar productos: " + e.getMessage());
        }
        
        model.addAttribute("titulo", "Kiwicash - Tecnología Premium");
        return "index";
    }
    
    @GetMapping("/productos")
    public String listarProductos(Model model) {
        try {
            System.out.println("🔄 Cargando todos los productos para catálogo...");
            List<Producto> productos = firebaseProductoService.getAllProductos();
            List<Producto> productosConStock = productos.stream()
                .filter(p -> p.getStock() != null && p.getStock() > 0)
                .collect(Collectors.toList());
            
            System.out.println("📦 Total productos con stock: " + productosConStock.size());
            
            model.addAttribute("productos", productosConStock);
            model.addAttribute("totalProductos", productosConStock.size());
            
        } catch (ExecutionException | InterruptedException e) {
            System.err.println("❌ Error al cargar productos: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("productos", List.of());
            model.addAttribute("totalProductos", 0);
            model.addAttribute("error", "Error al cargar productos: " + e.getMessage());
        }
        
        model.addAttribute("titulo", "Catálogo Completo - Kiwicash");
        return "productos";
    }
    
    @GetMapping("/ofertas")
    public String ofertasEspeciales(Model model) {
        try {
            System.out.println("🔄 Cargando ofertas...");
            List<Producto> ofertas = firebaseProductoService.getOfertas();
            List<Producto> ofertasConStock = ofertas.stream()
                .filter(p -> p.getStock() != null && p.getStock() > 0)
                .collect(Collectors.toList());
            
            System.out.println("🔥 Ofertas con stock: " + ofertasConStock.size());
            
            model.addAttribute("ofertas", ofertasConStock);
            model.addAttribute("totalOfertas", ofertasConStock.size());
            
        } catch (ExecutionException | InterruptedException e) {
            System.err.println("❌ Error al cargar ofertas: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("ofertas", List.of());
            model.addAttribute("totalOfertas", 0);
            model.addAttribute("error", "Error al cargar ofertas: " + e.getMessage());
        }
        
        model.addAttribute("titulo", "Ofertas Especiales - Kiwicash");
        return "ofertas";
    }
}