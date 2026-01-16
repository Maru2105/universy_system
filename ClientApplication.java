package org.example.Client;



import javax.swing.*;

public class ClientApplication {
    public static void main(String[] args) {
        // Базовый URL вашего сервера
        String baseUrl = "http://localhost:8080";

            // Общий HTTP-клиент
            ApiClient api = new ApiClient(baseUrl);

            // Запускаем Swing
            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame(api);
                login.setVisible(true);
            });
        }
    }