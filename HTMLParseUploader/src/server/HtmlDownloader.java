package server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class HtmlDownloader {

    private static final long MAX_SIZE = 15 * 1024 * 1024; // 15 MB

    public void saveText(String content, String outputPath) {
        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            System.out.println("html страница сохранена: " + outputPath);
        } catch (Exception e) {
            System.out.println("ошибка при сохранении html страницы: " + outputPath);
        }
    }

    public boolean download(String resourceUrl, String outputPath) {
        try {
            URL url = new URL(resourceUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            long contentLength = connection.getContentLengthLong();
            if (contentLength > MAX_SIZE) {
                System.out.println("ресурс слишком большой: " + resourceUrl);
                return false;
            }

            try (
                    InputStream inputStream = connection.getInputStream();
                    FileOutputStream outputStream = new FileOutputStream(outputPath)
            ) {
                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            System.out.println("ресурс сохранён: " + outputPath);
            return true;
        } catch (Exception e) {
            System.out.println("ошибка при скачивании ресурса: " + resourceUrl);
            return false;
        }
    }
    public String makeAbsolute(String baseUrl, String link) {
        try {
            URL base = new URL(baseUrl);
            return new URL(base, link).toString();
        } catch (Exception e) {
            return link;
        }
    }
}
