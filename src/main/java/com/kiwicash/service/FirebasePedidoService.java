package com.kiwicash.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.kiwicash.model.Pedido;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class FirebasePedidoService {

    private static final String COLLECTION_NAME = "pedidos";

    public String savePedido(Pedido pedido) throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        
        DocumentReference addedDocRef = dbFirestore.collection(COLLECTION_NAME).document(pedido.getId());
        ApiFuture<WriteResult> collectionsApiFuture = addedDocRef.set(pedido);
        return collectionsApiFuture.get().getUpdateTime().toString();
    }

    public Pedido getPedido(String documentId) throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        DocumentReference documentReference = dbFirestore.collection(COLLECTION_NAME).document(documentId);
        ApiFuture<DocumentSnapshot> future = documentReference.get();
        DocumentSnapshot document = future.get();

        Pedido pedido = null;
        if (document.exists()) {
            pedido = document.toObject(Pedido.class);
        }
        return pedido;
    }

    public List<Pedido> getAllPedidos() throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        
        List<Pedido> pedidos = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            Pedido pedido = document.toObject(Pedido.class);
            pedidos.add(pedido);
        }
        return pedidos;
    }

    public List<Pedido> getPedidosByUsuario(Long usuarioId) throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME)
                .whereEqualTo("usuarioId", usuarioId)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        
        List<Pedido> pedidos = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            Pedido pedido = document.toObject(Pedido.class);
            pedidos.add(pedido);
        }
        return pedidos;
    }

    public String actualizarEstadoPedido(String pedidoId, String nuevoEstado) throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<WriteResult> future = dbFirestore.collection(COLLECTION_NAME)
                .document(pedidoId)
                .update("estado", nuevoEstado);
        return future.get().getUpdateTime().toString();
    }

    public long getTotalPedidos() throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME).get();
        return future.get().getDocuments().size();
    }

    public double getIngresosTotales() throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<QuerySnapshot> future = dbFirestore.collection(COLLECTION_NAME).get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        
        return documents.stream()
                .mapToDouble(doc -> doc.getDouble("total"))
                .sum();
    }
}