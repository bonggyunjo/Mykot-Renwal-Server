package com.mrpd.server.global.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FirebaseConfig {

    @Value("${firebase.config-path:classpath:firebase-service-account.json}")
    private String configPath;

    @PostConstruct
    public void init() {
        try {
            InputStream serviceAccount;

            if (configPath.startsWith("classpath:")) {
                String path = configPath.replace("classpath:", "");
                serviceAccount = getClass().getClassLoader().getResourceAsStream(path);
            } else {
                serviceAccount = new FileInputStream(configPath);
            }

            if (serviceAccount == null) {
                throw new RuntimeException("Firebase 비공개 키를 찾을 수 없습니다. 경로: " + configPath);
            }

            FirebaseOptions options =
                    FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
        } catch (Exception e) {
            System.err.println("Firebase 초기화 중 에러 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
