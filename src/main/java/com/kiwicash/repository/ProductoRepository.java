package com.kiwicash.repository;

import com.kiwicash.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    List<Producto> findByCategoria(String categoria);
    List<Producto> findByMarca(String marca);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    List<Producto> findByPrecioBetween(BigDecimal precioMin, BigDecimal precioMax);
    List<Producto> findByStockGreaterThan(Integer stock);
    List<Producto> findByCategoriaAndMarca(String categoria, String marca);
    List<Producto> findByEsOfertaTrue();
    
    @Query("SELECT DISTINCT p.categoria FROM Producto p")
    List<String> findDistinctCategorias();
    
    @Query("SELECT DISTINCT p.marca FROM Producto p")
    List<String> findDistinctMarcas();
    
    @Query("SELECT p FROM Producto p WHERE p.esOferta = true ORDER BY p.descuento DESC")
    List<Producto> findOfertasDestacadas();
}