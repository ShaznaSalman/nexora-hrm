package com.nexora.hrm.files;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;

public class FirebaseStorageFileStore implements FileStore {
    private final Bucket bucket;

    public FirebaseStorageFileStore(Bucket bucket) {
        this.bucket = bucket;
    }

    @Override
    public void put(String path, byte[] data, String contentType) {
        bucket.create(path, data, contentType);
    }

    @Override
    public byte[] get(String path) {
        Blob blob = bucket.get(path);
        if (blob == null) throw new IllegalStateException("File missing from storage: " + path);
        return blob.getContent();
    }

    @Override
    public void delete(String path) {
        Blob blob = bucket.get(path);
        if (blob != null) blob.delete();
    }

    @Override
    public String backendName() {
        return "firebase-storage";
    }
}
