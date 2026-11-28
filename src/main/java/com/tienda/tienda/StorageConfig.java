package com.tienda.tienda;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.Resource;

@Configuration
public class StorageConfig {

    @Value("${firebase.credentials}")
    private Resource credenciales;

    @Bean
    @Lazy
    public Storage storage() throws IOException {
        if (!credenciales.isReadable()) {
            throw new IOException("Configure el archivo de credenciales de Firebase para subir imágenes.");
        }
        try (InputStream inputStream = credenciales.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(inputStream);
            return StorageOptions.newBuilder().setCredentials(credentials).build().getService();
        }
    }
    
}
