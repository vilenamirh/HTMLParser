import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

import client.HtmlParser;
import client.HtmlCrawler;

public class ParserGUI {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    public static void main(String[] args) {
        JFrame frame = new JFrame("HTML Parser");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 220, 250));

        // верхушка
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(230, 220, 250));

        JButton connectButton = new JButton("подключиться к серверу");
        JLabel statusLabel = new JLabel("статус: не подключено");

        topPanel.add(connectButton);
        topPanel.add(statusLabel);
        panel.add(topPanel, BorderLayout.NORTH);

        // логи
        JTextArea logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        frame.add(panel);
        frame.setVisible(true);

        connectButton.addActionListener(e -> {
            logArea.setText("");
            statusLabel.setText("статус: подключение...");
            connectButton.setEnabled(false);

            // принятие html страницы от сервера
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try (
                            Socket clientSocket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                            InputStream in = clientSocket.getInputStream();
                            OutputStream out = clientSocket.getOutputStream()
                    ){
                        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                        PrintWriter writer = new PrintWriter(out, true);

                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText("статус: подключено к серверу " + SERVER_ADDRESS + ":" + SERVER_PORT);
                            logArea.append("Успешно подключено к серверу!\n");
                        });

                        StringBuilder htmlBuilder = new StringBuilder();
                        String line;

                        while (!Objects.equals(line = reader.readLine(), "EOF")) {
                            htmlBuilder.append(line);
                        }

                        String html = htmlBuilder.toString();
                        String urlStr = reader.readLine();

                        SwingUtilities.invokeLater(() -> {
                            logArea.append("Получена html-страница от сервера\n");
                            logArea.append("Получен URL от сервера: " + urlStr + "\n");
                            logArea.append("Начинаем парсинг...\n");
                        });

                        HtmlParser crawler = new HtmlParser(message ->
                                SwingUtilities.invokeLater(() ->
                                        logArea.append(message + "\n")
                                )
                        );

                        // извлечение ссылок
                        HtmlCrawler parser = new HtmlCrawler();

                        List<String> links = parser.extractLinks(html);
                        List<String> resources = parser.extractResources(html);

                        if (!links.isEmpty()) {
                            writer.println(String.join("|", links));
                        }

                        for (String link : links) {

                            String htmlPage = crawler.parse(crawler.makeAbsolute(urlStr, link));
                            String encodedHtml = Base64.getEncoder().encodeToString(htmlPage.getBytes(StandardCharsets.UTF_8));
                            writer.println(encodedHtml);
                        }

                        if (!resources.isEmpty()) {
                            writer.println(String.join("|", resources));
                        }

                        SwingUtilities.invokeLater(() -> {
                            logArea.append("Html страниц отправлено на сервер: " + links.size() + "\n");
                            logArea.append("Ресурсов отправлено на сервер: " + resources.size() + "\n");
                            statusLabel.setText("статус: отключено от сервера");
                            connectButton.setEnabled(true);
                        });

                    } catch (IOException ex) {
                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText("статус: ошибка подключения");
                            connectButton.setEnabled(true);
                            logArea.append("Ошибка подключения: " + ex.getMessage() + "\n");
                        });
                    }
                }
            }).start();
        });
    }
}
