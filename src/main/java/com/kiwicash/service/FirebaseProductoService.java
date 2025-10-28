package com.kiwicash.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.kiwicash.model.Producto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Service
public class FirebaseProductoService {

    private static final String COLLECTION_NAME = "productos";

    public String saveProducto(Producto producto) throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            
            DocumentReference docRef;
            if (producto.getId() == null || producto.getId().isEmpty()) {
                docRef = dbFirestore.collection(COLLECTION_NAME).document();
                producto.setId(docRef.getId());
            } else {
                docRef = dbFirestore.collection(COLLECTION_NAME).document(producto.getId());
            }
            
            Map<String, Object> productoMap = convertirProductoAMap(producto);
            
            ApiFuture<WriteResult> result = docRef.set(productoMap);
            result.get();
            
            System.out.println("✅ Producto guardado en Firestore - ID: " + producto.getId() + " - Nombre: " + producto.getNombre());
            return "Producto guardado con ID: " + producto.getId();
            
        } catch (Exception e) {
            System.err.println("❌ Error al guardar producto: " + e.getMessage());
            throw new RuntimeException("Error al guardar producto en Firestore: " + e.getMessage(), e);
        }
    }

    public Producto getProducto(String documentId) throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            DocumentReference docRef = dbFirestore.collection(COLLECTION_NAME).document(documentId);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (document.exists()) {
                Producto producto = convertirMapAProducto(document.getData(), document.getId());
                System.out.println("🔍 Producto encontrado: " + producto.getNombre());
                return producto;
            }
            System.out.println("⚠️ Producto no encontrado: " + documentId);
            return null;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener producto " + documentId + ": " + e.getMessage());
            throw new RuntimeException("Error al obtener producto de Firestore: " + e.getMessage(), e);
        }
    }

    public List<Producto> getAllProductos() throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            
            System.out.println("📄 Documentos en Firestore: " + documents.size());
            
            List<Producto> productos = new ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                try {
                    Producto producto = convertirMapAProducto(document.getData(), document.getId());
                    if (producto != null) {
                        productos.add(producto);
                        System.out.println("📦 Producto cargado: " + producto.getNombre() + " (Stock: " + producto.getStock() + ")");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Error al convertir documento " + document.getId() + ": " + e.getMessage());
                }
            }
            
            System.out.println("✅ Total productos convertidos: " + productos.size());
            return productos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener productos: " + e.getMessage());
            throw new RuntimeException("Error al obtener productos de Firestore: " + e.getMessage(), e);
        }
    }

    // Métodos auxiliares para conversión (sin cambios)
    private Map<String, Object> convertirProductoAMap(Producto producto) {
        Map<String, Object> map = new HashMap<>();
        map.put("nombre", producto.getNombre());
        map.put("descripcion", producto.getDescripcion());
        map.put("precio", producto.getPrecio() != null ? producto.getPrecio().doubleValue() : null);
        map.put("precioOriginal", producto.getPrecioOriginal() != null ? producto.getPrecioOriginal().doubleValue() : null);
        map.put("stock", producto.getStock());
        map.put("categoria", producto.getCategoria());
        map.put("marca", producto.getMarca());
        map.put("imagenUrl", producto.getImagenUrl());
        map.put("esOferta", producto.getEsOferta());
        map.put("descuento", producto.getDescuento());
        map.put("fechaCreacion", producto.getFechaCreacion() != null ? producto.getFechaCreacion().toString() : null);
        map.put("fechaActualizacion", producto.getFechaActualizacion() != null ? producto.getFechaActualizacion().toString() : null);
        return map;
    }

    private Producto convertirMapAProducto(Map<String, Object> map, String id) {
        if (map == null) return null;
        
        try {
            Producto producto = new Producto();
            producto.setId(id);
            producto.setNombre((String) map.get("nombre"));
            producto.setDescripcion((String) map.get("descripcion"));
            
            // Convertir Double a BigDecimal
            if (map.get("precio") != null) {
                producto.setPrecio(BigDecimal.valueOf((Double) map.get("precio")));
            }
            if (map.get("precioOriginal") != null) {
                producto.setPrecioOriginal(BigDecimal.valueOf((Double) map.get("precioOriginal")));
            }
            
            // Convertir Long a Integer (Firestore puede devolver Long)
            Object stockObj = map.get("stock");
            if (stockObj != null) {
                if (stockObj instanceof Long) {
                    producto.setStock(((Long) stockObj).intValue());
                } else {
                    producto.setStock((Integer) stockObj);
                }
            } else {
                producto.setStock(0); // Valor por defecto
            }
            
            producto.setCategoria((String) map.get("categoria"));
            producto.setMarca((String) map.get("marca"));
            producto.setImagenUrl((String) map.get("imagenUrl"));
            
            // Manejar esOferta (puede ser null)
            Object esOfertaObj = map.get("esOferta");
            producto.setEsOferta(esOfertaObj != null ? (Boolean) esOfertaObj : false);
            
            // Manejar descuento
            Object descuentoObj = map.get("descuento");
            if (descuentoObj != null) {
                if (descuentoObj instanceof Long) {
                    producto.setDescuento(((Long) descuentoObj).intValue());
                } else {
                    producto.setDescuento((Integer) descuentoObj);
                }
            } else {
                producto.setDescuento(0);
            }
            
            return producto;
            
        } catch (Exception e) {
            System.err.println("❌ Error al convertir mapa a producto: " + e.getMessage());
            return null;
        }
    }

    public String updateProducto(Producto producto) throws ExecutionException, InterruptedException {
        try {
            if (producto.getId() == null || producto.getId().isEmpty()) {
                throw new RuntimeException("El producto debe tener un ID para actualizar");
            }
            
            Firestore dbFirestore = FirestoreClient.getFirestore();
            DocumentReference docRef = dbFirestore.collection(COLLECTION_NAME).document(producto.getId());
            
            Map<String, Object> productoMap = convertirProductoAMap(producto);
            ApiFuture<WriteResult> result = docRef.set(productoMap);
            result.get();
            
            return "Producto actualizado: " + producto.getId();
            
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar producto en Firestore: " + e.getMessage(), e);
        }
    }

    public String deleteProducto(String documentId) throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            ApiFuture<WriteResult> result = dbFirestore.collection(COLLECTION_NAME).document(documentId).delete();
            result.get();
            
            return "Producto eliminado: " + documentId;
            
        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar producto de Firestore: " + e.getMessage(), e);
        }
    }

    public List<Producto> getProductosByCategoria(String categoria) throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME)
                    .whereEqualTo("categoria", categoria)
                    .get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            
            List<Producto> productos = new ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                Producto producto = convertirMapAProducto(document.getData(), document.getId());
                if (producto != null) {
                    productos.add(producto);
                }
            }
            return productos;
            
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener productos por categoría: " + e.getMessage(), e);
        }
    }

    public List<Producto> getOfertas() throws ExecutionException, InterruptedException {
        try {
            Firestore dbFirestore = FirestoreClient.getFirestore();
            ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME)
                    .whereEqualTo("esOferta", true)
                    .get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            
            List<Producto> productos = new ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                Producto producto = convertirMapAProducto(document.getData(), document.getId());
                if (producto != null) {
                    productos.add(producto);
                }
            }
            return productos;
            
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener ofertas: " + e.getMessage(), e);
        }
    }
}