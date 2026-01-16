package org.example.Client;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainClientFrame extends JFrame {
    private final ApiClient api;
    private final Long userId;
    private final LoginFrame loginFrame;

    public MainClientFrame(ApiClient api, Long userId, LoginFrame loginFrame) {
        this.api = api;
        this.userId = userId;
        this.loginFrame = loginFrame;
        initUI();
    }

    private void initUI() {
        setTitle("University IS - Client");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // получаем роли текущего пользователя
        String path = "/api/users/" + userId + "/roles";
        List<String> roles = api.getList(path, String[].class);

        JTabbedPane tabs = new JTabbedPane();

        if (roles.contains("ROLE_STUDENT")) {
            // передаём loginFrame в конструктор панели студента
            tabs.addTab(
                    "Моё расписание",
                    new StudentClientPanel(api, loginFrame, userId)
            );
        }
        if (roles.contains("ROLE_TEACHER")) {
            tabs.addTab(
                    "Управление расписанием",
                    new TeacherClientPanel(api, loginFrame, userId)
            );
        }
        if (roles.contains("ROLE_ADMIN")) {
            tabs.addTab(
                    "Администрирование",
                    new AdminClientPanel(api,loginFrame)
            );
        }

        add(tabs, BorderLayout.CENTER);
    }
}
