package com.nexora.hrm.files;

/** Where attachment bytes live: Firebase Storage in production, a local folder otherwise. */
public interface FileStore {
    void put(String path, byte[] data, String contentType);

    byte[] get(String path);

    void delete(String path);

    String backendName();
}
