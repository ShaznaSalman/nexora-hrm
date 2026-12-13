package com.nexora.hrm.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.cloud.StorageClient;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.data.FirestoreDataStore;
import com.nexora.hrm.data.InMemoryDataStore;
import com.nexora.hrm.files.FileStore;
import com.nexora.hrm.files.FirebaseStorageFileStore;
import com.nexora.hrm.files.LocalFileStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Configuration
public class FirebaseConfig {
    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    /** The connected Firebase app, or empty when running without Firebase. */
    public record Firebase(Optional<FirebaseApp> app) {
    }

    @Bean
    public Firebase firebase(@Value("${app.firebase.credentials:}") String credentialsPath,
                             @Value("${app.firebase.use-default-credentials:false}") boolean useDefault,
                             @Value("${app.firebase.project-id:}") String projectId) throws Exception {
        GoogleCredentials credentials;
        if (useDefault) {
            // e.g. on Cloud Run, where the service account is provided by the platform
            credentials = GoogleCredentials.getApplicationDefault();
        } else if (credentialsPath != null && !credentialsPath.isBlank() && Files.exists(Path.of(credentialsPath))) {
            try (InputStream in = new FileInputStream(credentialsPath)) {
                credentials = GoogleCredentials.fromStream(in);
            }
        } else {
            log.warn("No Firebase credentials configured. Using the in-memory data store and local file storage - data resets on restart.");
            return new Firebase(Optional.empty());
        }
        FirebaseOptions.Builder options = FirebaseOptions.builder().setCredentials(credentials);
        if (projectId != null && !projectId.isBlank()) options.setProjectId(projectId);
        FirebaseApp app = FirebaseApp.getApps().isEmpty() ? FirebaseApp.initializeApp(options.build()) : FirebaseApp.getInstance();
        log.info("Connected to Firebase project {}", FirestoreClient.getFirestore(app).getOptions().getProjectId());
        return new Firebase(Optional.of(app));
    }

    @Bean
    public DataStore dataStore(Firebase firebase) {
        return firebase.app()
                .<DataStore>map(app -> new FirestoreDataStore(FirestoreClient.getFirestore(app)))
                .orElseGet(InMemoryDataStore::new);
    }

    @Bean
    public FileStore fileStore(Firebase firebase,
                               @Value("${app.firebase.storage-bucket:}") String bucket,
                               @Value("${app.files.local-dir:./data/uploads}") String localDir) {
        if (firebase.app().isPresent() && !bucket.isBlank()) {
            log.info("Attachments are stored in Firebase Storage bucket {}", bucket);
            return new FirebaseStorageFileStore(StorageClient.getInstance(firebase.app().get()).bucket(bucket));
        }
        log.info("Attachments are stored on local disk in {}", Path.of(localDir).toAbsolutePath());
        return new LocalFileStore(Path.of(localDir));
    }
}
