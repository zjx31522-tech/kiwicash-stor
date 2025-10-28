package com.kiwicash.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Carrito {
    private List<ItemCarrito> items;

    public Carrito() {
        this.items = new ArrayList<>();
    }

    public void agregarItem(Producto producto, int cantidad) {
        Optional<ItemCarrito> itemExistente = items.stream()
                .filter(item -> item.getProducto().getId().equals(producto.getId()))
                .findFirst();

        if (itemExistente.isPresent()) {
            ItemCarrito item = itemExistente.get();
            int nuevaCantidad = item.getCantidad() + cantidad;
            
            // Validar stock máximo
            if (nuevaCantidad <= producto.getStock()) {
                item.setCantidad(nuevaCantidad);
            } else {
                throw new RuntimeException("No hay suficiente stock. Máximo disponible: " + producto.getStock());
            }
        } else {
            // Validar que la cantidad no exceda el stock
            if (cantidad <= producto.getStock()) {
                items.add(new ItemCarrito(producto, cantidad));
            } else {
                throw new RuntimeException("No hay suficiente stock. Máximo disponible: " + producto.getStock());
            }
        }
    }

    public void actualizarCantidad(String productoId, int cantidad) {
        ItemCarrito item = items.stream()
                .filter(i -> i.getProducto().getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Producto no encontrado en el carrito"));
        
        // Validar stock
        if (cantidad <= item.getProducto().getStock()) {
            item.setCantidad(cantidad);
        } else {
            throw new RuntimeException("No hay suficiente stock. Máximo disponible: " + item.getProducto().getStock());
        }
    }

    public void eliminarItem(String productoId) {
        items.removeIf(item -> item.getProducto().getId().equals(productoId));
    }

    public double calcularSubtotal(String productoId) {
        return items.stream()
                .filter(item -> item.getProducto().getId().equals(productoId))
                .findFirst()
                .map(ItemCarrito::getSubtotal)
                .orElse(0.0);
    }

    public double getTotal() {
        return items.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
    }

    public int getTotalItems() {
        return items.stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}