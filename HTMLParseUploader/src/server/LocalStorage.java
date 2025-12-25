package server;

import java.io.File;
import java.net.URL;

public class LocalStorage {
    private static final String ROOT_DIR = "data";

    public LocalStorage() {
        createBaseDirs();
    }

    // архитектура папок
    private void createBaseDirs() {
        new File(ROOT_DIR + "/pages").mkdirs();
        new File(ROOT_DIR + "/images").mkdirs();
        new File(ROOT_DIR + "/css").mkdirs();
        new File(ROOT_DIR + "/js").mkdirs();
        new File(ROOT_DIR + "/other").mkdirs();
    }

    public String getPathForHtml(String pageUrl) { return ROOT_DIR + "/pages/" + sanitizeFileName(pageUrl) + ".html"; }

    public String getPathForResource(String resourceUrl) {
        try {
            URL url = new URL(resourceUrl);
            String path = url.getPath();

            if (path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".gif")) {
                return ROOT_DIR + "/images/" + getFileName(path);
            }

            if (path.endsWith(".css")) {
                return ROOT_DIR + "/css/" + getFileName(path);
            }

            if (path.endsWith(".js")) {
                return ROOT_DIR + "/js/" + getFileName(path);
            }

        } catch (Exception ignored) {
        }

        return ROOT_DIR + "/other/" + sanitizeFileName(resourceUrl);
    }

    private String getFileName(String path) {
        return path.substring(path.lastIndexOf("/") + 1);
    }

    private String sanitizeFileName(String url) { return url.replaceAll("[^a-zA-Z0-9]", "_"); }
}
