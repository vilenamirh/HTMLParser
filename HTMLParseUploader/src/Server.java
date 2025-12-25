import server.HtmlDownloader;
import server.LocalStorage;

import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class Server {

    private static final String URL = "https://www.vlsu.ru/";
    private static final String HTML_PAGE = "index.html";
    private static final int PORT = 12345;

    public static void main(String[] args) {

        // считываение и отправка html страницы клиенту
        LocalStorage storage = new LocalStorage();
        HtmlDownloader downloader = new HtmlDownloader();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Сервер запущен на порту " + PORT);
            Socket clientSocket = serverSocket.accept();

            try (
                    OutputStream out = clientSocket.getOutputStream();
                    InputStream in = clientSocket.getInputStream();
                    PrintWriter writer = new PrintWriter(out, true);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in))
            ){

                System.out.println("Подключение клиента " + clientSocket.getInetAddress());

                try (BufferedReader fileReader = new BufferedReader(new FileReader(HTML_PAGE))) {

                    String line;
                    while ((line = fileReader.readLine()) != null) {
                        writer.println(line);
                    }
                    writer.println("EOF");
                }

                System.out.println("Html страница " + HTML_PAGE + " отправлена клиенту");
                writer.println(URL);
                System.out.println("URL " + URL + " отправлен клиенту");


                // принятие ресурсов от клиента
                // html-страницы
                System.out.println("Ожидание ответа от клиента...");
                String linksResponse = reader.readLine();

                if (linksResponse != null && !linksResponse.isEmpty()) {

                    System.out.println("Клиент нашел ссылки:");
                    int linksCount = 0;

                    List<String> brokenLinks = new ArrayList<String>();
                    String[] links = linksResponse.split("\\|");
                    for (int i = 0; i < links.length; i++) {

                        System.out.println((i + 1) + ". " + links[i]);
                        String absoluteUrl = downloader.makeAbsolute(URL, links[i]);

                        String encodedHtml = reader.readLine();
                        byte[] htmlBytes = Base64.getDecoder().decode(encodedHtml);
                        String content = new String(htmlBytes, StandardCharsets.UTF_8);

                        if (!content.isEmpty()) {
                            String path = storage.getPathForHtml(absoluteUrl);
                            downloader.saveText(content, path);
                            linksCount++;
                        }
                        else {
                            brokenLinks.add(absoluteUrl);
                            System.out.println("Клиенту не удалось получить доступ к html странице");
                        }
                    }
                    System.out.println("В папку pages скачано html страниц: " + linksCount);
                    System.out.println("Не удалось получить доступ к страницам:");
                    for (String brokenLink : brokenLinks) System.out.println(brokenLink);
                }
                else {
                    System.out.println("Ошибка!");
                }

                // ресурсы
                String resourcesResponse = reader.readLine();

                if (resourcesResponse != null && !resourcesResponse.isEmpty()) {

                    System.out.println("Клиент нашел ресурсы:");
                    int resourcesCount = 0;
                    List<String> brokenResources = new ArrayList<String>();
                    String[] resources = resourcesResponse.split("\\|");

                    for (int i = 0; i < resources.length; i++) {
                        System.out.println((i + 1) + ". " + resources[i]);
                        String absoluteUrl = downloader.makeAbsolute(URL, resources[i]);

                        String path = storage.getPathForResource(absoluteUrl);
                        if (downloader.download(absoluteUrl, path)) resourcesCount++;
                        else brokenResources.add(absoluteUrl);
                    }

                    System.out.println("В папки css, js, images, other скачано ресурсов: " + resourcesCount);
                    System.out.println("Не удалось получить доступ к ресурсам:");
                    for (String brokenResource : brokenResources) System.out.println(brokenResource);
                }
                else {
                    System.out.println("Ошибка!");
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Скачивание всех ресурсов завершено");
    }
}