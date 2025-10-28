package com.kiwicash.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
public class Producto {
    
    @Id
    private String id;
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres")
    @Column(nullable = false, length = 500)
    private String descripcion;
    
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;
    
    @Column(name = "precio_original")
    private BigDecimal precioOriginal;
    
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer stock;
    
    @NotBlank(message = "La categoría es obligatoria")
    @Column(nullable = false, length = 50)
    private String categoria;
    
    @NotBlank(message = "La marca es obligatoria")
    @Column(nullable = false, length = 50)
    private String marca;
    
    @Column(name = "imagen_url")
    private String imagenUrl;
    
    @Column(name = "es_oferta")
    private Boolean esOferta = false;
    
    @Column(name = "descuento")
    private Integer descuento = 0;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
    
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
    
    // Constructor por defecto requerido para Firestore
    public Producto() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public Producto(String nombre, String descripcion, BigDecimal precio, BigDecimal precioOriginal, 
                   Integer stock, String categoria, String marca, String imagenUrl, 
                   Boolean esOferta, Integer descuento) {
        this();
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.precioOriginal = precioOriginal;
        this.stock = stock;
        this.categoria = categoria;
        this.marca = marca;
        this.imagenUrl = imagenUrl;
        this.esOferta = esOferta;
        this.descuento = descuento;
    }
    
    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { 
        this.id = id; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { 
        this.descripcion = descripcion; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { 
        this.precio = precio; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public BigDecimal getPrecioOriginal() { return precioOriginal; }
    public void setPrecioOriginal(BigDecimal precioOriginal) { 
        this.precioOriginal = precioOriginal;
    }
    
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { 
        this.stock = stock; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { 
        this.categoria = categoria; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getMarca() { return marca; }
    public void setMarca(String marca) { 
        this.marca = marca; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { 
        this.imagenUrl = imagenUrl; 
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public Boolean getEsOferta() { return esOferta; }
    public void setEsOferta(Boolean esOferta) { 
        this.esOferta = esOferta; 
    }
    
    public Integer getDescuento() { return descuento; }
    public void setDescuento(Integer descuento) { 
        this.descuento = descuento; 
    }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { 
        this.fechaCreacion = fechaCreacion; 
    }
    
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { 
        this.fechaActualizacion = fechaActualizacion; 
    }
    
    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
}