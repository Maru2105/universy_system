package org.example.Client;

import org.example.Client.DTO.*;
import org.example.Client.model.User;
import org.example.Client.model.Student;
import org.example.Client.model.Teacher;
import org.example.Client.model.Group;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class AdminClientPanel extends JPanel {
    private final ApiClient api;
    private final LoginFrame loginFrame;
    private final DefaultTableModel model;

    public AdminClientPanel(ApiClient api, LoginFrame loginFrame) {
        this.api = api;
        this.loginFrame = loginFrame;

        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // левая панель с кнопками
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createTitledBorder("Администрирование"));

        JButton btnPlan       = new JButton("Учебный план");
        JButton btnReport     = new JButton("Отчёт по нагрузке");
        JButton btnRes        = new JButton("Распределение ресурсов");
        JButton btnAddStud    = new JButton("Добавить студента");
        JButton btnAddTeach   = new JButton("Добавить преподавателя");
        JButton btnAddSubj    = new JButton("Добавить предмет");
        JButton btnAssign     = new JButton("Назначить предмет группе");
        JButton btnExit       = new JButton("Выход");

        for (JButton b : new JButton[]{
                btnPlan, btnReport, btnRes,
                btnAddStud, btnAddTeach,
                btnAddSubj, btnAssign,
                btnExit
        }) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            controls.add(b);
            controls.add(Box.createVerticalStrut(8));
        }
        controls.remove(controls.getComponentCount()-1); // убрать пустой снизу

        add(controls, BorderLayout.WEST);

        // центральная таблица
        model = new DefaultTableModel();
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // слушатели
        btnPlan     .addActionListener(e -> loadStudyPlan());
        btnReport   .addActionListener(e -> loadLoadReport());
        btnRes      .addActionListener(e -> loadResources());
        btnAddStud  .addActionListener(e -> showAddStudentDialog());
        btnAddTeach .addActionListener(e -> showAddTeacherDialog());
        btnAddSubj  .addActionListener(e -> showAddSubjectDialog());
        btnAssign   .addActionListener(e -> showAssignSubjectDialog());
        btnExit     .addActionListener(e -> {
            SwingUtilities.getWindowAncestor(this).dispose();
            loginFrame.setVisible(true);
        });
    }

    private void loadStudyPlan() {
        // GET /api/admin/plan → Map<Группа, Кол-во занятий>
        Map<String, Long> plan = api.get("/api/admin/plan", Map.class);
        model.setColumnIdentifiers(new Object[]{"Группа", "Количество занятий"});
        model.setRowCount(0);
        for (Map.Entry<String, Long> e : plan.entrySet()) {
            model.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }

    private void loadLoadReport() {
        // GET /api/admin/report → Map<Преподаватель, Часы>
        Map<String, Long> report = api.get("/api/admin/report", Map.class);
        model.setColumnIdentifiers(new Object[]{"Преподаватель", "Часы"});
        model.setRowCount(0);
        for (Map.Entry<String, Long> e : report.entrySet()) {
            model.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }

    private void loadResources() {
        // POST /api/admin/resources → Map<Аудитория, Кол-во занятий>
        Map<String, Long> res = api.postForObject("/api/admin/resources", null, Map.class);
        model.setColumnIdentifiers(new Object[]{"Аудитория", "Занятий"});
        model.setRowCount(0);
        for (Map.Entry<String, Long> e : res.entrySet()) {
            model.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }

    private void showAddStudentDialog() {
        JTextField tfLogin   = new JTextField();
        JTextField tfPass    = new JTextField();
        JTextField tfName    = new JTextField();
        JTextField tfEmail   = new JTextField();
        JTextField tfGroupId = new JTextField();

        Object[] msg = {
                "Логин:",    tfLogin,
                "Пароль:",   tfPass,
                "Имя:",      tfName,
                "Email:",    tfEmail,
                "ID группы:",tfGroupId
        };

        if (JOptionPane.showConfirmDialog(this, msg, "Новый студент",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        StudentCreateDto dto = new StudentCreateDto();
        dto.setUsername(tfLogin.getText());
        dto.setPassword(tfPass.getText());
        dto.setName(tfName.getText());
        dto.setEmail(tfEmail.getText());
        dto.setGroupId(Long.parseLong(tfGroupId.getText()));

        IdResponse resp = api.postForObject(
                "/api/admin/students",
                dto,
                IdResponse.class
        );
        JOptionPane.showMessageDialog(this,
                "Создан студент с ID=" + resp.getId());
    }


    private void showAddTeacherDialog() {
        JTextField tfLogin     = new JTextField();
        JTextField tfPass      = new JTextField();
        JTextField tfName      = new JTextField();
        JTextField tfSubjectId = new JTextField();  // <-- новое поле

        Object[] msg = {
                "Логин:",       tfLogin,
                "Пароль:",      tfPass,
                "Имя:",         tfName,
                "ID предмета:", tfSubjectId   // <-- метка для нового поля
        };

        if (JOptionPane.showConfirmDialog(this, msg, "Новый преподаватель",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        TeacherCreateDto dto = new TeacherCreateDto();
        dto.setUsername(tfLogin.getText());
        dto.setPassword(tfPass.getText());
        dto.setName(tfName.getText());
        dto.setSubjectId(Long.parseLong(tfSubjectId.getText()));  // <-- установка нового поля

        IdResponse resp = api.postForObject(
                "/api/admin/teachers",
                dto,
                IdResponse.class
        );
        JOptionPane.showMessageDialog(this,
                "Создан преподаватель с ID=" + resp.getId());
    }
    private void showAddSubjectDialog() {
        JTextField tfTitle = new JTextField();
        Object[] msg = {"Название предмета:", tfTitle};
        if (JOptionPane.showConfirmDialog(this, msg, "Новый предмет",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        SubjectCreateDto dto = new SubjectCreateDto();
        dto.setTitle(tfTitle.getText());

        IdResponse resp = api.postForObject(
                "/api/admin/subjects",
                dto,
                IdResponse.class
        );
        JOptionPane.showMessageDialog(this,
                "Создан предмет с ID=" + resp.getId());
    }

    private void showAssignSubjectDialog() {
        JTextField tfGroupId    = new JTextField();
        JTextField tfSubjectId  = new JTextField();
        JTextField tfTeacherId  = new JTextField();
        JTextField tfAudienceId = new JTextField();
        JTextField tfDay        = new JTextField(); // e.g. MONDAY
        JTextField tfStart      = new JTextField(); // HH:mm
        JTextField tfEnd        = new JTextField(); // HH:mm

        Object[] msg = {
                "ID группы:",    tfGroupId,
                "ID предмета:",  tfSubjectId,
                "ID преподавателя:", tfTeacherId,
                "ID аудитории:", tfAudienceId,
                "День недели:",  tfDay,
                "Время начала (HH:mm):", tfStart,
                "Время конца (HH:mm):",  tfEnd
        };
        if (JOptionPane.showConfirmDialog(this, msg, "Новое занятие",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        ScheduleEntryCreateDto dto = new ScheduleEntryCreateDto();
        dto.setGroupId(Long.parseLong(tfGroupId.getText()));
        dto.setSubjectId(Long.parseLong(tfSubjectId.getText()));
        dto.setTeacherId(Long.parseLong(tfTeacherId.getText()));
        dto.setAudienceId(Long.parseLong(tfAudienceId.getText()));
        dto.setDayOfWeek(tfDay.getText());
        dto.setStartTime(tfStart.getText());
        dto.setEndTime(tfEnd.getText());

        IdResponse resp = api.postForObject(
                "/api/admin/schedule-entries",
                dto,
                IdResponse.class
        );
        JOptionPane.showMessageDialog(this,
                "Добавлено занятие с ID=" + resp.getId());
    }
}
