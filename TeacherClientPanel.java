package org.example.Client;

import org.example.Client.model.Audience;
import org.example.Client.model.Group;
import org.example.Client.model.ScheduleEntry;
import org.example.Client.model.Teacher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class TeacherClientPanel extends JPanel {
    private final ApiClient api;
    private final LoginFrame loginFrame;
    private final Teacher teacher;
    private final DefaultTableModel model;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale RU = new Locale("ru");

    public TeacherClientPanel(ApiClient api, LoginFrame loginFrame, Long teacherId) {
        this.api = api;
        this.loginFrame = loginFrame;
        // Загружаем данные текущего преподавателя
        this.teacher = api.get("/api/teachers/by-user/" + teacherId, Teacher.class);

        setLayout(new BorderLayout(10,10));

        // --- Верхняя панель с именем и кнопками
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        JLabel lblName   = new JLabel("Преподаватель: " + teacher.getName());
        JButton btnSched = new JButton("Моё расписание");
        JButton btnGroups= new JButton("Список групп");
        JButton btnAuds  = new JButton("Список аудиторий");
        JButton btnExit  = new JButton("Выход");

        top.add(lblName);
        top.add(btnSched);
        top.add(btnGroups);
        top.add(btnAuds);
        top.add(btnExit);
        add(top, BorderLayout.NORTH);

        // --- Таблица
        model = new DefaultTableModel(
                new Object[]{"День","Группа","Предмет","Аудитория","Начало","Конец"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        // --- Обработчики
        btnSched.addActionListener(e -> showSchedule());
        btnGroups.addActionListener(e -> showGroups());
        btnAuds.addActionListener(e -> showAudiences());
        btnExit.addActionListener(e -> {
            SwingUtilities.getWindowAncestor(this).dispose();
            loginFrame.setVisible(true);
        });

        // По умолчанию показываем расписание
        showSchedule();
    }

    private void showSchedule() {
        List<ScheduleEntry> list = api.getList(
                "/api/teachers/" + teacher.getId() + "/schedule",
                ScheduleEntry[].class
        );
        model.setColumnIdentifiers(
                new Object[]{"День","Группа","Предмет","Аудитория","Начало","Конец"}
        );
        model.setRowCount(0);
        for (ScheduleEntry en : list) {
            DayOfWeek day = en.getDayOfWeek();
            String dayName = day.getDisplayName(TextStyle.FULL, RU);
            model.addRow(new Object[]{
                    dayName,
                    en.getGroup().getName(),
                    en.getSubject().getTitle(),
                    en.getAudience().getNumber(),
                    en.getStartTime().format(TIME_FMT),
                    en.getEndTime().format(TIME_FMT)
            });
        }
    }

    private void showGroups() {
        List<Group> groups = api.getList(
                "/api/teachers/groups",
                Group[].class
        );
        model.setColumnIdentifiers(
                new Object[]{"ID группы","Название","Факультет"}
        );
        model.setRowCount(0);
        groups.forEach(g -> model.addRow(new Object[]{
                g.getId(), g.getName(),
                g.getFaculty() != null ? g.getFaculty().getName() : "-"
        }));
    }

    private void showAudiences() {
        List<Audience> auds = api.getList(
                "/api/teachers/audiences",
                Audience[].class
        );
        model.setColumnIdentifiers(
                new Object[]{"Номер","Вместимость"}
        );
        model.setRowCount(0);
        auds.forEach(a -> model.addRow(new Object[]{
                a.getNumber(), a.getCapacity()
        }));
    }
}
