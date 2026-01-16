package org.example.Client;

import org.example.Client.model.ScheduleEntry;
import org.example.Client.model.Student;
import org.example.Client.model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class StudentClientPanel extends JPanel {
    private final ApiClient api;
    private final LoginFrame loginFrame;
    private final Student student;
    private final DefaultTableModel model;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale RU = new Locale("ru");

    private static final List<LocalTime> SLOT_STARTS = List.of(
            LocalTime.of(9, 0), LocalTime.of(11, 0),
            LocalTime.of(13, 0), LocalTime.of(15, 0),
            LocalTime.of(17, 0)
    );
    private static final List<LocalTime> SLOT_ENDS = List.of(
            LocalTime.of(10, 30), LocalTime.of(12, 30),
            LocalTime.of(14, 30), LocalTime.of(16, 30),
            LocalTime.of(18, 30)
    );

    public StudentClientPanel(ApiClient api, LoginFrame loginFrame, Long studentId) {
        this.api = api;
        this.loginFrame = loginFrame;
        // Запрашиваем данные текущего студента
        this.student = api.get("/api/students/by-user/" + studentId, Student.class);
        setLayout(new BorderLayout(10,10));

        // --- Верхняя панель с кнопками и именем
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel lblName = new JLabel("Студент: " + student.getName());
        JButton btnSched = new JButton("Расписание");
        JButton btnSubs  = new JButton("Предметы");
        JButton btnMates = new JButton("Моя группа");
        JButton btnExit  = new JButton("Выход");

        top.add(lblName);
        top.add(btnSched);
        top.add(btnSubs);
        top.add(btnMates);
        top.add(btnExit);
        add(top, BorderLayout.NORTH);

        // --- Таблица
        model = new DefaultTableModel(new Object[]{}, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Обработчики
        btnSched.addActionListener(e -> showWeeklySchedule());
        btnSubs .addActionListener(e -> showSubjects());
        btnMates.addActionListener(e -> showGroupMates());
        btnExit .addActionListener(e -> {
            // просто возвращаемся на форму логина
            SwingUtilities.getWindowAncestor(this).dispose();
            loginFrame.setVisible(true);
        });

        // При открытии сразу показываем расписание
        showWeeklySchedule();
    }

    private void showWeeklySchedule() {
        // заголовки
        model.setColumnIdentifiers(new Object[]{
                "День","Начало","Конец","Предмет","Аудитория"
        });
        model.setRowCount(0);

        // получаем и группируем
        List<ScheduleEntry> all = api.getList(
                "/api/students/" + student.getId() + "/schedule",
                ScheduleEntry[].class
        );
        Map<DayOfWeek,List<ScheduleEntry>> byDay = all.stream()
                .collect(Collectors.groupingBy(ScheduleEntry::getDayOfWeek));

        DayOfWeek[] days = {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        };

        for (DayOfWeek day : days) {
            String dayName = day.getDisplayName(TextStyle.FULL, RU);
            List<ScheduleEntry> entries = byDay.getOrDefault(day, Collections.emptyList());
            Map<LocalTime,ScheduleEntry> map = entries.stream()
                    .collect(Collectors.toMap(
                            ScheduleEntry::getStartTime,
                            e -> e,
                            (a,b) -> a
                    ));

            for (int i = 0; i < SLOT_STARTS.size(); i++) {
                LocalTime st = SLOT_STARTS.get(i);
                LocalTime en = SLOT_ENDS.get(i);
                ScheduleEntry e = map.get(st);

                model.addRow(new Object[]{
                        i==0 ? dayName : "",
                        st.format(TIME_FMT),
                        en.format(TIME_FMT),
                        e!=null ? e.getSubject().getTitle() : "-",
                        e!=null ? e.getAudience().getNumber() : "-"
                });
            }
        }
    }

    private void showSubjects() {
        model.setColumnIdentifiers(new Object[]{"Название предмета"});
        model.setRowCount(0);

        List<Subject> subs = api.getList(
                "/api/students/" + student.getId() + "/subjects",
                Subject[].class
        );
        for (Subject sub : subs) {
            model.addRow(new Object[]{ sub.getTitle() });
        }
    }

    private void showGroupMates() {
        model.setColumnIdentifiers(new Object[]{"ID","Имя","Email"});
        model.setRowCount(0);

        Student[] mates = api.getList(
                "/api/students/" + student.getId() + "/mates",
                Student[].class
        ).toArray(new Student[0]);

        for (Student m : mates) {
            model.addRow(new Object[]{ m.getId(), m.getName(), m.getEmail() });
        }
    }
}
