package org.example.Client;

import org.example.Client.model.User;

import javax.swing.*;

public class LoginFrame extends JFrame {
    private final ApiClient api;

    public LoginFrame(ApiClient api) {
        super("Login");
        this.api = api;
        setSize(300, 150);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        var userField = new JTextField();
        var passField = new JPasswordField();
        var btn = new JButton("Login");

        add(new JLabel("Username:"));
        add(userField);
        add(new JLabel("Password:"));
        add(passField);
        add(btn);

        btn.addActionListener(e -> {
            User user = api.login(userField.getText(), new String(passField.getPassword()));
            if (user != null) {
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    MainClientFrame main = new MainClientFrame(api, user.getId(), this);
                    main.setVisible(true);
                });
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
