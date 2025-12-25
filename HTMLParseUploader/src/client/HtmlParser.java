package client;

import java.io.*;
import java.net.*;


public class HtmlParser {
    //логирование
    private final Logger logger;

    public HtmlParser(Logger logger) {
        this.logger = logger;
    }

    private void log(String message) {
        logger.log(message);
    }

    private static final long MAX_SIZE = 15 * 1024 * 1024; // 15 MB

    public String parse(String urlStr) {

        String html = "";

        try {
            log("подключение к: " + urlStr + "...");

            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            long contentLength = connection.getContentLengthLong();
            if (contentLength > MAX_SIZE) {
                System.out.println("html страница больше 15МБ!");
                return "";
            }

            log("скачивание html страницы...");
            InputStream inputStream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            StringBuilder htmlBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                htmlBuilder.append(line).append("\n");
            }
            reader.close();

            html = htmlBuilder.toString();
            log("html страница скачана, размер: " + html.length());

        } catch (Exception e) {
            log("ошибка: " + e.getMessage());
        }

        return html;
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
