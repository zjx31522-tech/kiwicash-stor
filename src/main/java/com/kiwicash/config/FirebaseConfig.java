package com.kiwicash.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.annotation.PostConstruct;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initialize() {
        try {
            // Cargar el archivo de configuración de Firebase
            InputStream serviceAccount = new ClassPathResource("firebase-service-account.json").getInputStream();
            
            FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setProjectId("kiwicash-store")
                .build();
                
            // Verificar si Firebase ya está inicializado
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("✅ Firebase inicializado correctamente");
                System.out.println("🔗 Proyecto: kiwicash-store");
                System.out.println("📁 Base de datos: Firestore");
            } else {
                System.out.println("ℹ️ Firebase ya estaba inicializado");
            }
        } catch (IOException e) {
            System.err.println("❌ Error al cargar firebase-service-account.json: " + e.getMessage());
            System.err.println("💡 Verifica que el archivo esté en: src/main/resources/firebase-service-account.json");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error al inicializar Firebase: " + e.getMessage());
            e.printStackTrace();
        }
    }
}