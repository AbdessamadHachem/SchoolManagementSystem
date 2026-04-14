import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/madrid?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "admin";
    private static final String PASSWORD = "Reaper123";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage());
            return null;
        }
    }
}

class ThemeColors {
    public static final Color PRIMARY = new Color(108, 99, 255);
    public static final Color SECONDARY = new Color(255, 101, 132);
    public static final Color ACCENT = new Color(54, 209, 220);
    public static final Color DARK_BG = new Color(26, 26, 46);
    public static final Color CARD_BG = new Color(22, 33, 62);
    public static final Color LIGHT_TEXT = new Color(245, 245, 245);
    public static final Color SUCCESS = new Color(46, 204, 113);
    public static final Color WARNING = new Color(241, 196, 15);
    public static final Color DANGER = new Color(231, 76, 60);
    public static final Color STUDENT_COLOR = new Color(78, 205, 196);
    public static final Color TEACHER_COLOR = new Color(255, 107, 107);
}

class RoundedButton extends JButton {
    private Color backgroundColor;
    private Color hoverColor;
    private Color pressedColor;
    private int radius;

    public RoundedButton(String text, Color bgColor, Color hoverColor, int radius) {
        super(text);
        this.backgroundColor = bgColor;
        this.hoverColor = hoverColor;
        this.pressedColor = bgColor.darker();
        this.radius = radius;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(backgroundColor);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(pressedColor);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(hoverColor);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (getModel().isPressed()) {
            g2.setColor(pressedColor);
        } else if (getModel().isRollover()) {
            g2.setColor(hoverColor);
        } else {
            g2.setColor(backgroundColor);
        }

        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        super.paintComponent(g);
        g2.dispose();
    }
}

abstract class User {
    protected int id;
    protected String username;
    protected String password;
    protected String fullName;
    protected String role;

    public User(int id, String username, String password, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public abstract void showGUI();

    public String getFullName() {
        return fullName;
    }

    public int getId() {
        return id;
    }
}

class Teacher extends User {
    private int teacherId;

    public Teacher(int userId, int teacherId, String username, String password, String fullName) {
        super(userId, username, password, fullName, "teacher");
        this.teacherId = teacherId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    @Override
    public void showGUI() {
        SwingUtilities.invokeLater(() -> {
            TeacherDashboard dashboard = new TeacherDashboard(this);
            dashboard.setVisible(true);
        });
    }
}

class Student extends User {
    private int studentId;

    public Student(int userId, int studentId, String username, String password, String fullName) {
        super(userId, username, password, fullName, "student");
        this.studentId = studentId;
    }

    public int getStudentId() {
        return studentId;
    }

    @Override
    public void showGUI() {
        SwingUtilities.invokeLater(() -> {
            StudentDashboard dashboard = new StudentDashboard(this);
            dashboard.setVisible(true);
        });
    }
}


class Admin extends User {
    public Admin(int userId, String username, String password, String fullName) {
        super(userId, username, password, fullName, "admin");
    }

    @Override
    public void showGUI() {
        SwingUtilities.invokeLater(() -> {
            AdminDashboard dashboard = new AdminDashboard(this);
            dashboard.setVisible(true);
        });
    }
}


class AssignmentRecord {
    public int assignmentId;
    public int studentId;
    public String studentName;
    public String subjectName;
    public Float grade;
    public String status;
    public java.sql.Date assignmentDate;

    public AssignmentRecord(int assignmentId, int studentId, String studentName, String subjectName,
                            Float grade, String status, java.sql.Date assignmentDate) {
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subjectName = subjectName;
        this.grade = grade;
        this.status = status;
        this.assignmentDate = assignmentDate;
    }
}


class TeacherDashboard extends JFrame {
    private Teacher teacher;
    private JTable assignmentsTable;
    private DefaultTableModel tableModel;

    public TeacherDashboard(Teacher teacher) {
        this.teacher = teacher;
        initComponents();
        loadAssignments();
    }

    private void initComponents() {
        setTitle("🎓 Teacher Dashboard - " + teacher.getFullName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.DARK_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeColors.CARD_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("👨‍🏫 Welcome, " + teacher.getFullName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(ThemeColors.LIGHT_TEXT);

        RoundedButton logoutBtn = new RoundedButton("Logout",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 20);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(ThemeColors.DARK_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Assignment ID", "Student Name", "Subject", "Grade", "Status", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        assignmentsTable = new JTable(tableModel);
        assignmentsTable.setRowHeight(40);
        assignmentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        assignmentsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        assignmentsTable.getTableHeader().setBackground(ThemeColors.PRIMARY);
        assignmentsTable.getTableHeader().setForeground(Color.WHITE);

        assignmentsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (column == 3 && value != null && !value.toString().isEmpty()) {
                    try {
                        float gradeValue = Float.parseFloat(value.toString());
                        if (gradeValue >= 80) {
                            c.setBackground(ThemeColors.SUCCESS);
                            c.setForeground(Color.BLACK);
                        } else if (gradeValue >= 50) {
                            c.setBackground(ThemeColors.WARNING);
                            c.setForeground(Color.BLACK);
                        } else {
                            c.setBackground(ThemeColors.DANGER);
                            c.setForeground(Color.WHITE);
                        }
                    } catch (Exception e) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                } else if (column == 4) {
                    String status = value != null ? value.toString() : "";
                    if (status.equals("graded")) {
                        c.setBackground(ThemeColors.SUCCESS);
                        c.setForeground(Color.BLACK);
                    } else if (status.equals("pending")) {
                        c.setBackground(ThemeColors.WARNING);
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                } else {
                    c.setBackground(row % 2 == 0 ? new Color(240, 240, 240) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                if (isSelected) {
                    c.setBackground(ThemeColors.ACCENT);
                    c.setForeground(Color.WHITE);
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(assignmentsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeColors.PRIMARY, 2));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(ThemeColors.DARK_BG);

        RoundedButton addGradeBtn = new RoundedButton(" Add/Edit Grade",
                ThemeColors.TEACHER_COLOR, ThemeColors.TEACHER_COLOR.brighter(), 20);
        addGradeBtn.addActionListener(e -> showAddGradeDialog());

        RoundedButton refreshBtn = new RoundedButton(" Refresh",
                ThemeColors.ACCENT, ThemeColors.ACCENT.brighter(), 20);
        refreshBtn.addActionListener(e -> loadAssignments());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addGradeBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void loadAssignments() {
        tableModel.setRowCount(0);
        List<AssignmentRecord> assignments = AssignmentDAO.getTeacherAssignments(teacher.getTeacherId());

        for (AssignmentRecord a : assignments) {
            String gradeDisplay = (a.grade != null) ? String.format("%.0f", a.grade) : "";
            String dateDisplay = (a.assignmentDate != null) ? a.assignmentDate.toString() : "";

            tableModel.addRow(new Object[]{
                    a.assignmentId,
                    a.studentName,
                    a.subjectName,
                    gradeDisplay,
                    a.status,
                    dateDisplay
            });
        }
    }

    private void showAddGradeDialog() {
        JDialog dialog = new JDialog(this, "Add/Edit Grade", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("📝 Grade Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        JLabel assignmentIdLabel = new JLabel("Assignment ID:");
        assignmentIdLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(assignmentIdLabel, gbc);

        JTextField assignmentIdField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(assignmentIdField, gbc);

        JLabel gradeLabel = new JLabel("Grade (0-100):");
        gradeLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(gradeLabel, gbc);

        JTextField gradeField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(gradeField, gbc);

        JLabel dateLabel = new JLabel("Due Date (YYYY-MM-DD):");
        dateLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(dateLabel, gbc);

        JTextField dateField = new JTextField(15);
        dateField.setText("2024-03-20");
        gbc.gridx = 1;
        panel.add(dateField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(ThemeColors.CARD_BG);

        RoundedButton saveBtn = new RoundedButton("💾 Save",
                ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancelBtn = new RoundedButton("❌ Cancel",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);

        saveBtn.addActionListener(e -> {
            try {
                int assignmentId = Integer.parseInt(assignmentIdField.getText());
                float gradeVal = Float.parseFloat(gradeField.getText());
                String dateStr = dateField.getText();

                if (gradeVal < 0 || gradeVal > 100) {
                    JOptionPane.showMessageDialog(dialog, "❌ Grade must be between 0 and 100!");
                    return;
                }

                if (AssignmentDAO.updateAssignment(assignmentId, gradeVal, dateStr)) {
                    JOptionPane.showMessageDialog(dialog, "✅ Grade saved successfully!");
                    loadAssignments();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "❌ Error saving grade!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "❌ Invalid input! Please check all fields.");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}


class StudentDashboard extends JFrame {
    private Student student;
    private JTable assignmentsTable;
    private DefaultTableModel tableModel;
    private JLabel totalSubjectsLabel;
    private JLabel averageGradeLabel;
    private JLabel bestGradeLabel;

    public StudentDashboard(Student student) {
        this.student = student;
        initComponents();
        loadAssignments();
    }

    private void initComponents() {
        setTitle(" Student Dashboard - " + student.getFullName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.DARK_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeColors.CARD_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(" Welcome, " + student.getFullName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(ThemeColors.LIGHT_TEXT);

        RoundedButton logoutBtn = new RoundedButton("Logout",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 20);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(ThemeColors.DARK_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(ThemeColors.DARK_BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        totalSubjectsLabel = createStatCard(" Total Subjects", "0", ThemeColors.PRIMARY);
        averageGradeLabel = createStatCard(" Average Grade", "0.00", ThemeColors.ACCENT);
        bestGradeLabel = createStatCard(" Best Grade", "0.00", ThemeColors.SUCCESS);

        statsPanel.add(totalSubjectsLabel);
        statsPanel.add(averageGradeLabel);
        statsPanel.add(bestGradeLabel);

        String[] columns = {"Subject", "Grade", "Status", "Assignment Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        assignmentsTable = new JTable(tableModel);
        assignmentsTable.setRowHeight(40);
        assignmentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        assignmentsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        assignmentsTable.getTableHeader().setBackground(ThemeColors.STUDENT_COLOR);
        assignmentsTable.getTableHeader().setForeground(Color.WHITE);

        assignmentsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (column == 1 && value != null && !value.toString().isEmpty()) {
                    try {
                        float gradeValue = Float.parseFloat(value.toString());
                        if (gradeValue >= 80) {
                            c.setBackground(ThemeColors.SUCCESS);
                            c.setForeground(Color.BLACK);
                        } else if (gradeValue >= 50) {
                            c.setBackground(ThemeColors.WARNING);
                            c.setForeground(Color.BLACK);
                        } else {
                            c.setBackground(ThemeColors.DANGER);
                            c.setForeground(Color.WHITE);
                        }
                    } catch (Exception e) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                } else {
                    c.setBackground(row % 2 == 0 ? new Color(240, 240, 240) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                if (isSelected) {
                    c.setBackground(ThemeColors.ACCENT);
                    c.setForeground(Color.WHITE);
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(assignmentsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeColors.STUDENT_COLOR, 2));

        contentPanel.add(statsPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JLabel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    private void loadAssignments() {
        tableModel.setRowCount(0);
        List<AssignmentRecord> assignments = AssignmentDAO.getStudentAssignments(student.getStudentId());

        float total = 0;
        float bestGrade = 0;
        int gradedCount = 0;

        for (AssignmentRecord a : assignments) {
            if (a.grade != null) {
                total += a.grade;
                if (a.grade > bestGrade) bestGrade = a.grade;
                gradedCount++;
            }

            String gradeDisplay = (a.grade != null) ? String.format("%.0f", a.grade) : "";
            String dateDisplay = (a.assignmentDate != null) ? a.assignmentDate.toString() : "";

            tableModel.addRow(new Object[]{
                    a.subjectName,
                    gradeDisplay,
                    a.status,
                    dateDisplay
            });
        }

        float average = gradedCount > 0 ? total / gradedCount : 0;
        updateStats(gradedCount, average, bestGrade);
    }

    private void updateStats(int subjectCount, float average, float bestGrade) {
        totalSubjectsLabel.setText(String.valueOf(subjectCount));
        averageGradeLabel.setText(String.format("%.2f", average));
        bestGradeLabel.setText(String.format("%.2f", bestGrade));
    }
}


class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle(" Brother School Management System");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.DARK_BG);

        JLabel titleLabel = new JLabel(" Brother School Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(ThemeColors.LIGHT_TEXT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(ThemeColors.DARK_BG);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        loginPanel.add(userLabel, gbc);

        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeColors.PRIMARY, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        gbc.gridx = 1;
        loginPanel.add(usernameField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        loginPanel.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeColors.PRIMARY, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        gbc.gridx = 1;
        loginPanel.add(passwordField, gbc);

        RoundedButton loginBtn = new RoundedButton("Login",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 25);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.setPreferredSize(new Dimension(200, 50));
        loginBtn.addActionListener(e -> performLogin());

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(30, 0, 0, 0);
        loginPanel.add(loginBtn, gbc);

        JLabel userTypeLabel = new JLabel("Demo Credentials:");
        userTypeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userTypeLabel.setForeground(ThemeColors.LIGHT_TEXT);
        userTypeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 3;
        loginPanel.add(userTypeLabel, gbc);

        RoundedButton studentBtn = new RoundedButton(" Student Demo",
                ThemeColors.STUDENT_COLOR, ThemeColors.STUDENT_COLOR.brighter(), 20);
        studentBtn.addActionListener(e -> {
            usernameField.setText("ahmed.yousef");
            passwordField.setText("$2y$10$AbCdEfGhIjKlMnOpQrStUv");
        });

        RoundedButton teacherBtn = new RoundedButton(" Teacher Demo",
                ThemeColors.TEACHER_COLOR, ThemeColors.TEACHER_COLOR.brighter(), 20);
        teacherBtn.addActionListener(e -> {
            usernameField.setText("dr.nasser");
            passwordField.setText("$2y$10$tUvWxYzAbCdEfGhIjKlMnOp");
        });

        RoundedButton adminBtn = new RoundedButton(" Admin Demo",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 20);
        adminBtn.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123"); // ضع كلمة مرور الأدمن التجريبية هنا
        });

        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 5, 5, 5);
        loginPanel.add(studentBtn, gbc);

        gbc.gridx = 1;
        loginPanel.add(teacherBtn, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        loginPanel.add(adminBtn, gbc);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(loginPanel, BorderLayout.CENTER);

        passwordField.addActionListener(e -> performLogin());

        add(mainPanel);
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Please enter both username and password!");
            return;
        }

        User user = UserDAO.login(username, password);
        if (user != null) {
            dispose();
            user.showGUI();
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Invalid login credentials!\nPlease try again.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}


class UserDAO {
    public static User login(String username, String password) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;

        try {

            String sql = "SELECT u.user_id, u.username, u.role, " +
                    "COALESCE(t.teacher_id, 0) as teacher_id, " +
                    "COALESCE(s.student_id, 0) as student_id, " +
                    "COALESCE(t.full_name, s.full_name, u.full_name) as full_name " +
                    "FROM User u " +
                    "LEFT JOIN Teacher t ON u.user_id = t.user_id " +
                    "LEFT JOIN Student s ON u.user_id = s.user_id " +
                    "WHERE u.username = ? AND u.password = ?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                int userId = rs.getInt("user_id");
                String fullName = rs.getString("full_name");

                if (role.equals("teacher")) {
                    int teacherId = rs.getInt("teacher_id");
                    return new Teacher(userId, teacherId, username, password, fullName);
                } else if (role.equals("student")) {
                    int studentId = rs.getInt("student_id");
                    return new Student(userId, studentId, username, password, fullName);
                } else if (role.equals("admin")) {
                    return new Admin(userId, username, password, fullName);
                }
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
        }

        return null;
    }
}


class AssignmentDAO {
    public static List<AssignmentRecord> getTeacherAssignments(int teacherId) {
        List<AssignmentRecord> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;

        try {
            String sql = "SELECT a.assignment_id, a.student_id, a.grade, a.status, a.assignment_date, " +
                    "s.full_name as student_name, sub.subject_name " +
                    "FROM Assignments a " +
                    "JOIN Student s ON a.student_id = s.student_id " +
                    "JOIN Subject sub ON a.subject_id = sub.subject_id " +
                    "WHERE sub.teacher_id = ? " +
                    "ORDER BY a.assignment_date DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new AssignmentRecord(
                        rs.getInt("assignment_id"),
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("subject_name"),
                        rs.getFloat("grade"),
                        rs.getString("status"),
                        rs.getDate("assignment_date")
                ));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static List<AssignmentRecord> getStudentAssignments(int studentId) {
        List<AssignmentRecord> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;

        try {
            String sql = "SELECT a.assignment_id, a.grade, a.status, a.assignment_date, " +
                    "sub.subject_name " +
                    "FROM Assignments a " +
                    "JOIN Subject sub ON a.subject_id = sub.subject_id " +
                    "WHERE a.student_id = ? " +
                    "ORDER BY a.assignment_date DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new AssignmentRecord(
                        rs.getInt("assignment_id"),
                        studentId,
                        "", // student name not needed
                        rs.getString("subject_name"),
                        rs.getFloat("grade"),
                        rs.getString("status"),
                        rs.getDate("assignment_date")
                ));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static boolean updateAssignment(int assignmentId, float grade, String dateStr) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            String sql = "UPDATE Assignments SET grade = ?, status = 'graded', assignment_date = ? WHERE assignment_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setFloat(1, grade);
            stmt.setDate(2, java.sql.Date.valueOf(dateStr));
            stmt.setInt(3, assignmentId);

            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

class AdminDAO {

    // Students
    public static List<String[]> getAllStudents() {
        List<String[]> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            String sql = "SELECT s.student_id, u.user_id, u.username, s.full_name FROM Student s JOIN User u ON s.user_id = u.user_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("student_id")),
                        String.valueOf(rs.getInt("user_id")),
                        rs.getString("username"),
                        rs.getString("full_name")
                });
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addStudent(String username, String password, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            String uSql = "INSERT INTO User (username, password, role, full_name) VALUES (?, ?, 'student', ?)";
            PreparedStatement uStmt = conn.prepareStatement(uSql, Statement.RETURN_GENERATED_KEYS);
            uStmt.setString(1, username);
            uStmt.setString(2, password);
            uStmt.setString(3, fullName);
            int uRows = uStmt.executeUpdate();
            if (uRows == 0) { conn.rollback(); conn.close(); return false; }
            ResultSet keys = uStmt.getGeneratedKeys();
            int userId = -1;
            if (keys.next()) userId = keys.getInt(1);
            if (userId == -1) { conn.rollback(); conn.close(); return false; }

            String sSql = "INSERT INTO Student (user_id, full_name) VALUES (?, ?)";
            PreparedStatement sStmt = conn.prepareStatement(sSql);
            sStmt.setInt(1, userId);
            sStmt.setString(2, fullName);
            sStmt.executeUpdate();

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }

    public static boolean updateStudent(int studentId, String username, String password, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            // find user_id
            String findSql = "SELECT user_id FROM Student WHERE student_id = ?";
            PreparedStatement fStmt = conn.prepareStatement(findSql);
            fStmt.setInt(1, studentId);
            ResultSet rs = fStmt.executeQuery();
            if (!rs.next()) { conn.close(); return false; }
            int userId = rs.getInt("user_id");

            String uSql = "UPDATE User SET username = ?, password = ?, full_name = ? WHERE user_id = ?";
            PreparedStatement uStmt = conn.prepareStatement(uSql);
            uStmt.setString(1, username);
            uStmt.setString(2, password);
            uStmt.setString(3, fullName);
            uStmt.setInt(4, userId);
            uStmt.executeUpdate();

            String sSql = "UPDATE Student SET full_name = ? WHERE student_id = ?";
            PreparedStatement sStmt = conn.prepareStatement(sSql);
            sStmt.setString(1, fullName);
            sStmt.setInt(2, studentId);
            sStmt.executeUpdate();

            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteStudent(int studentId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            String findSql = "SELECT user_id FROM Student WHERE student_id = ?";
            PreparedStatement fStmt = conn.prepareStatement(findSql);
            fStmt.setInt(1, studentId);
            ResultSet rs = fStmt.executeQuery();
            if (!rs.next()) { conn.close(); return false; }
            int userId = rs.getInt("user_id");

            String delStudent = "DELETE FROM Student WHERE student_id = ?";
            PreparedStatement ds = conn.prepareStatement(delStudent);
            ds.setInt(1, studentId);
            ds.executeUpdate();

            String delUser = "DELETE FROM User WHERE user_id = ?";
            PreparedStatement du = conn.prepareStatement(delUser);
            du.setInt(1, userId);
            du.executeUpdate();

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }


    public static List<String[]> getAllTeachers() {
        List<String[]> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            String sql = "SELECT t.teacher_id, u.user_id, u.username, t.full_name FROM Teacher t JOIN User u ON t.user_id = u.user_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("teacher_id")),
                        String.valueOf(rs.getInt("user_id")),
                        rs.getString("username"),
                        rs.getString("full_name")
                });
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addTeacher(String username, String password, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            String uSql = "INSERT INTO User (username, password, role, full_name) VALUES (?, ?, 'teacher', ?)";
            PreparedStatement uStmt = conn.prepareStatement(uSql, Statement.RETURN_GENERATED_KEYS);
            uStmt.setString(1, username);
            uStmt.setString(2, password);
            uStmt.setString(3, fullName);
            int uRows = uStmt.executeUpdate();
            if (uRows == 0) { conn.rollback(); conn.close(); return false; }
            ResultSet keys = uStmt.getGeneratedKeys();
            int userId = -1;
            if (keys.next()) userId = keys.getInt(1);
            if (userId == -1) { conn.rollback(); conn.close(); return false; }

            String tSql = "INSERT INTO Teacher (user_id, full_name) VALUES (?, ?)";
            PreparedStatement tStmt = conn.prepareStatement(tSql);
            tStmt.setInt(1, userId);
            tStmt.setString(2, fullName);
            tStmt.executeUpdate();

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }

    public static boolean updateTeacher(int teacherId, String username, String password, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String findSql = "SELECT user_id FROM Teacher WHERE teacher_id = ?";
            PreparedStatement fStmt = conn.prepareStatement(findSql);
            fStmt.setInt(1, teacherId);
            ResultSet rs = fStmt.executeQuery();
            if (!rs.next()) { conn.close(); return false; }
            int userId = rs.getInt("user_id");

            String uSql = "UPDATE User SET username = ?, password = ?, full_name = ? WHERE user_id = ?";
            PreparedStatement uStmt = conn.prepareStatement(uSql);
            uStmt.setString(1, username);
            uStmt.setString(2, password);
            uStmt.setString(3, fullName);
            uStmt.setInt(4, userId);
            uStmt.executeUpdate();

            String tSql = "UPDATE Teacher SET full_name = ? WHERE teacher_id = ?";
            PreparedStatement tStmt = conn.prepareStatement(tSql);
            tStmt.setString(1, fullName);
            tStmt.setInt(2, teacherId);
            tStmt.executeUpdate();

            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteTeacher(int teacherId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            String findSql = "SELECT user_id FROM Teacher WHERE teacher_id = ?";
            PreparedStatement fStmt = conn.prepareStatement(findSql);
            fStmt.setInt(1, teacherId);
            ResultSet rs = fStmt.executeQuery();
            if (!rs.next()) { conn.close(); return false; }
            int userId = rs.getInt("user_id");

            String delTeacher = "DELETE FROM Teacher WHERE teacher_id = ?";
            PreparedStatement dt = conn.prepareStatement(delTeacher);
            dt.setInt(1, teacherId);
            dt.executeUpdate();

            String delUser = "DELETE FROM User WHERE user_id = ?";
            PreparedStatement du = conn.prepareStatement(delUser);
            du.setInt(1, userId);
            du.executeUpdate();

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }

    // Subjects
    public static List<String[]> getAllSubjects() {
        List<String[]> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            String sql = "SELECT sub.subject_id, sub.subject_name, sub.teacher_id, t.full_name as teacher_name " +
                    "FROM Subject sub LEFT JOIN Teacher t ON sub.teacher_id = t.teacher_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("subject_id")),
                        rs.getString("subject_name"),
                        String.valueOf(rs.getInt("teacher_id")),
                        rs.getString("teacher_name") != null ? rs.getString("teacher_name") : ""
                });
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addSubject(String subjectName, Integer teacherId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "INSERT INTO Subject (subject_name, teacher_id) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, subjectName);
            if (teacherId != null) stmt.setInt(2, teacherId); else stmt.setNull(2, Types.INTEGER);
            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateSubject(int subjectId, String subjectName, Integer teacherId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "UPDATE Subject SET subject_name = ?, teacher_id = ? WHERE subject_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, subjectName);
            if (teacherId != null) stmt.setInt(2, teacherId); else stmt.setNull(2, Types.INTEGER);
            stmt.setInt(3, subjectId);
            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteSubject(int subjectId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "DELETE FROM Subject WHERE subject_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subjectId);
            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public static List<AssignmentRecord> getAllAssignments() {
        List<AssignmentRecord> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            String sql = "SELECT a.assignment_id, a.student_id, a.grade, a.status, a.assignment_date, s.full_name as student_name, sub.subject_name " +
                    "FROM Assignments a " +
                    "LEFT JOIN Student s ON a.student_id = s.student_id " +
                    "LEFT JOIN Subject sub ON a.subject_id = sub.subject_id " +
                    "ORDER BY a.assignment_date DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new AssignmentRecord(
                        rs.getInt("assignment_id"),
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("subject_name"),
                        rs.getFloat("grade"),
                        rs.getString("status"),
                        rs.getDate("assignment_date")
                ));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean deleteAssignment(int assignmentId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "DELETE FROM Assignments WHERE assignment_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, assignmentId);
            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public static List<String[]> getAllUsers() {
        List<String[]> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            String sql = "SELECT user_id, username, role, full_name FROM User";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("user_id")),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("full_name")
                });
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addUser(String username, String password, String role, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            String uSql = "INSERT INTO User (username, password, role, full_name) VALUES (?, ?, ?, ?)";
            PreparedStatement uStmt = conn.prepareStatement(uSql, Statement.RETURN_GENERATED_KEYS);
            uStmt.setString(1, username);
            uStmt.setString(2, password);
            uStmt.setString(3, role);
            uStmt.setString(4, fullName);
            int rows = uStmt.executeUpdate();
            if (rows == 0) { conn.rollback(); conn.close(); return false; }
            ResultSet keys = uStmt.getGeneratedKeys();
            int userId = -1;
            if (keys.next()) userId = keys.getInt(1);

            if (role.equals("student")) {
                String sSql = "INSERT INTO Student (user_id, full_name) VALUES (?, ?)";
                PreparedStatement sStmt = conn.prepareStatement(sSql);
                sStmt.setInt(1, userId);
                sStmt.setString(2, fullName);
                sStmt.executeUpdate();
            } else if (role.equals("teacher")) {
                String tSql = "INSERT INTO Teacher (user_id, full_name) VALUES (?, ?)";
                PreparedStatement tStmt = conn.prepareStatement(tSql);
                tStmt.setInt(1, userId);
                tStmt.setString(2, fullName);
                tStmt.executeUpdate();
            } // admin only in User

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }

    public static boolean updateUser(int userId, String username, String password, String role, String fullName) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "UPDATE User SET username = ?, password = ?, role = ?, full_name = ? WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.setString(4, fullName);
            stmt.setInt(5, userId);
            int rows = stmt.executeUpdate();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteUser(int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);
            // try delete child records if exist
            String delStudent = "DELETE FROM Student WHERE user_id = ?";
            PreparedStatement ds = conn.prepareStatement(delStudent);
            ds.setInt(1, userId);
            ds.executeUpdate();

            String delTeacher = "DELETE FROM Teacher WHERE user_id = ?";
            PreparedStatement dt = conn.prepareStatement(delTeacher);
            dt.setInt(1, userId);
            dt.executeUpdate();

            String delUser = "DELETE FROM User WHERE user_id = ?";
            PreparedStatement du = conn.prepareStatement(delUser);
            du.setInt(1, userId);
            du.executeUpdate();

            conn.commit();
            conn.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return false;
        }
    }
}

/* ============================
   ========== NEW: AdminDashboard =
   (matches style of Teacher/Student)
   ============================ */
class AdminDashboard extends JFrame {
    private Admin admin;

    // Tabs components
    private JTable studentsTable;
    private DefaultTableModel studentsModel;

    private JTable teachersTable;
    private DefaultTableModel teachersModel;

    private JTable subjectsTable;
    private DefaultTableModel subjectsModel;

    private JTable assignmentsTable;
    private DefaultTableModel assignmentsModel;

    private JTable usersTable;
    private DefaultTableModel usersModel;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        initComponents();
        loadAllData();
    }

    private void initComponents() {
        setTitle("🛠 Admin Dashboard - " + admin.getFullName());
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.DARK_BG);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeColors.CARD_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel titleLabel = new JLabel("🔧 Admin Panel - " + admin.getFullName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(ThemeColors.LIGHT_TEXT);

        RoundedButton logoutBtn = new RoundedButton("Logout",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 20);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(ThemeColors.DARK_BG);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Students Tab
        JPanel studentsPanel = new JPanel(new BorderLayout());
        studentsPanel.setBackground(ThemeColors.DARK_BG);
        studentsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        String[] studentsCols = {"Student ID", "User ID", "Username", "Full Name"};
        studentsModel = new DefaultTableModel(studentsCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentsTable = new JTable(studentsModel);
        configureTable(studentsTable, ThemeColors.STUDENT_COLOR);
        JScrollPane studentsScroll = new JScrollPane(studentsTable);
        studentsScroll.setBorder(BorderFactory.createLineBorder(ThemeColors.STUDENT_COLOR, 2));
        studentsPanel.add(studentsScroll, BorderLayout.CENTER);

        JPanel stButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        stButtons.setBackground(ThemeColors.DARK_BG);
        RoundedButton addStudent = new RoundedButton(" Add Student",
                ThemeColors.STUDENT_COLOR, ThemeColors.STUDENT_COLOR.brighter(), 18);
        RoundedButton editStudent = new RoundedButton(" Edit Student",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 18);
        RoundedButton delStudent = new RoundedButton(" Delete Student",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 18);

        addStudent.addActionListener(e -> showAddStudentDialog());
        editStudent.addActionListener(e -> showEditStudentDialog());
        delStudent.addActionListener(e -> deleteSelectedStudent());

        stButtons.add(addStudent);
        stButtons.add(editStudent);
        stButtons.add(delStudent);
        studentsPanel.add(stButtons, BorderLayout.SOUTH);

        // Teachers Tab
        JPanel teachersPanel = new JPanel(new BorderLayout());
        teachersPanel.setBackground(ThemeColors.DARK_BG);
        teachersPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        String[] teachersCols = {"Teacher ID", "User ID", "Username", "Full Name"};
        teachersModel = new DefaultTableModel(teachersCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        teachersTable = new JTable(teachersModel);
        configureTable(teachersTable, ThemeColors.TEACHER_COLOR);
        JScrollPane teachersScroll = new JScrollPane(teachersTable);
        teachersScroll.setBorder(BorderFactory.createLineBorder(ThemeColors.TEACHER_COLOR, 2));
        teachersPanel.add(teachersScroll, BorderLayout.CENTER);

        JPanel tButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tButtons.setBackground(ThemeColors.DARK_BG);
        RoundedButton addTeacher = new RoundedButton(" Add Teacher",
                ThemeColors.TEACHER_COLOR, ThemeColors.TEACHER_COLOR.brighter(), 18);
        RoundedButton editTeacher = new RoundedButton(" Edit Teacher",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 18);
        RoundedButton delTeacher = new RoundedButton(" Delete Teacher",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 18);

        addTeacher.addActionListener(e -> showAddTeacherDialog());
        editTeacher.addActionListener(e -> showEditTeacherDialog());
        delTeacher.addActionListener(e -> deleteSelectedTeacher());

        tButtons.add(addTeacher);
        tButtons.add(editTeacher);
        tButtons.add(delTeacher);
        teachersPanel.add(tButtons, BorderLayout.SOUTH);

        // Subjects Tab
        JPanel subjectsPanel = new JPanel(new BorderLayout());
        subjectsPanel.setBackground(ThemeColors.DARK_BG);
        subjectsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        String[] subjectsCols = {"Subject ID", "Subject Name", "Teacher ID", "Teacher Name"};
        subjectsModel = new DefaultTableModel(subjectsCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        subjectsTable = new JTable(subjectsModel);
        configureTable(subjectsTable, ThemeColors.PRIMARY);
        JScrollPane subjectsScroll = new JScrollPane(subjectsTable);
        subjectsScroll.setBorder(BorderFactory.createLineBorder(ThemeColors.PRIMARY, 2));
        subjectsPanel.add(subjectsScroll, BorderLayout.CENTER);

        JPanel subButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        subButtons.setBackground(ThemeColors.DARK_BG);
        RoundedButton addSubject = new RoundedButton(" Add Subject",
                ThemeColors.SECONDARY, ThemeColors.SECONDARY.brighter(), 18);
        RoundedButton editSubject = new RoundedButton(" Edit Subject",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 18);
        RoundedButton delSubject = new RoundedButton(" Delete Subject",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 18);

        addSubject.addActionListener(e -> showAddSubjectDialog());
        editSubject.addActionListener(e -> showEditSubjectDialog());
        delSubject.addActionListener(e -> deleteSelectedSubject());

        subButtons.add(addSubject);
        subButtons.add(editSubject);
        subButtons.add(delSubject);
        subjectsPanel.add(subButtons, BorderLayout.SOUTH);

        // Assignments Tab
        JPanel assignmentsPanel = new JPanel(new BorderLayout());
        assignmentsPanel.setBackground(ThemeColors.DARK_BG);
        assignmentsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        String[] assignmentsCols = {"Assignment ID", "Student ID", "Student Name", "Subject", "Grade", "Status", "Due Date"};
        assignmentsModel = new DefaultTableModel(assignmentsCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        assignmentsTable = new JTable(assignmentsModel);
        configureTable(assignmentsTable, ThemeColors.ACCENT);
        JScrollPane assignmentsScroll = new JScrollPane(assignmentsTable);
        assignmentsScroll.setBorder(BorderFactory.createLineBorder(ThemeColors.ACCENT, 2));
        assignmentsPanel.add(assignmentsScroll, BorderLayout.CENTER);

        JPanel aButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aButtons.setBackground(ThemeColors.DARK_BG);
        RoundedButton refreshAssignments = new RoundedButton(" Refresh",
                ThemeColors.ACCENT, ThemeColors.ACCENT.brighter(), 18);
        RoundedButton delAssignmentBtn = new RoundedButton(" Delete Assignment",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 18);

        refreshAssignments.addActionListener(e -> loadAssignments());
        delAssignmentBtn.addActionListener(e -> deleteSelectedAssignment());

        aButtons.add(refreshAssignments);
        aButtons.add(delAssignmentBtn);
        assignmentsPanel.add(aButtons, BorderLayout.SOUTH);

        // Users Tab
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBackground(ThemeColors.DARK_BG);
        usersPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        String[] usersCols = {"User ID", "Username", "Role", "Full Name"};
        usersModel = new DefaultTableModel(usersCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = new JTable(usersModel);
        configureTable(usersTable, ThemeColors.PRIMARY);
        JScrollPane usersScroll = new JScrollPane(usersTable);
        usersScroll.setBorder(BorderFactory.createLineBorder(ThemeColors.PRIMARY, 2));
        usersPanel.add(usersScroll, BorderLayout.CENTER);

        JPanel uButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        uButtons.setBackground(ThemeColors.DARK_BG);
        RoundedButton addUserBtn = new RoundedButton(" Add User",
                ThemeColors.PRIMARY, ThemeColors.PRIMARY.brighter(), 18);
        RoundedButton editUserBtn = new RoundedButton(" Edit User",
                ThemeColors.ACCENT, ThemeColors.ACCENT.brighter(), 18);
        RoundedButton delUserBtn = new RoundedButton(" Delete User",
                ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 18);

        addUserBtn.addActionListener(e -> showAddUserDialog());
        editUserBtn.addActionListener(e -> showEditUserDialog());
        delUserBtn.addActionListener(e -> deleteSelectedUser());

        uButtons.add(addUserBtn);
        uButtons.add(editUserBtn);
        uButtons.add(delUserBtn);
        usersPanel.add(uButtons, BorderLayout.SOUTH);

        // Add tabs
        tabs.addTab("Students", studentsPanel);
        tabs.addTab("Teachers", teachersPanel);
        tabs.addTab("Subjects", subjectsPanel);
        tabs.addTab("Assignments", assignmentsPanel);
        tabs.addTab("Users", usersPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void configureTable(JTable table, Color headerColor) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(headerColor);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                c.setBackground(row % 2 == 0 ? new Color(240, 240, 240) : Color.WHITE);
                c.setForeground(Color.BLACK);

                if (isSelected) {
                    c.setBackground(ThemeColors.ACCENT);
                    c.setForeground(Color.WHITE);
                }

                return c;
            }
        });
    }

    private void loadAllData() {
        loadStudents();
        loadTeachers();
        loadSubjects();
        loadAssignments();
        loadUsers();
    }

    private void loadStudents() {
        studentsModel.setRowCount(0);
        List<String[]> students = AdminDAO.getAllStudents();
        for (String[] s : students) {
            studentsModel.addRow(new Object[]{s[0], s[1], s[2], s[3]});
        }
    }

    private void loadTeachers() {
        teachersModel.setRowCount(0);
        List<String[]> teachers = AdminDAO.getAllTeachers();
        for (String[] t : teachers) {
            teachersModel.addRow(new Object[]{t[0], t[1], t[2], t[3]});
        }
    }

    private void loadSubjects() {
        subjectsModel.setRowCount(0);
        List<String[]> subs = AdminDAO.getAllSubjects();
        for (String[] s : subs) {
            subjectsModel.addRow(new Object[]{s[0], s[1], s[2], s[3]});
        }
    }

    private void loadAssignments() {
        assignmentsModel.setRowCount(0);
        List<AssignmentRecord> assigns = AdminDAO.getAllAssignments();
        for (AssignmentRecord a : assigns) {
            String gradeDisplay = (a.grade != null) ? String.format("%.0f", a.grade) : "";
            String dateDisplay = (a.assignmentDate != null) ? a.assignmentDate.toString() : "";
            assignmentsModel.addRow(new Object[]{
                    a.assignmentId,
                    a.studentId,
                    a.studentName,
                    a.subjectName,
                    gradeDisplay,
                    a.status,
                    dateDisplay
            });
        }
    }

    private void loadUsers() {
        usersModel.setRowCount(0);
        List<String[]> users = AdminDAO.getAllUsers();
        for (String[] u : users) {
            usersModel.addRow(new Object[]{u[0], u[1], u[2], u[3]});
        }
    }

    // ===== Student dialogs & actions =====
    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "Add Student", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(userLabel, gbc);

        JTextField userField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(passLabel, gbc);

        JTextField passField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }
            if (AdminDAO.addStudent(username, password, name)) {
                JOptionPane.showMessageDialog(dialog, "Student added successfully!");
                dialog.dispose();
                loadStudents();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error adding student!");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditStudentDialog() {
        int sel = studentsTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int studentId = Integer.parseInt(String.valueOf(studentsModel.getValueAt(sel, 0)));
        int userId = Integer.parseInt(String.valueOf(studentsModel.getValueAt(sel, 1)));
        String username = String.valueOf(studentsModel.getValueAt(sel, 2));
        String fullName = String.valueOf(studentsModel.getValueAt(sel, 3));

        JDialog dialog = new JDialog(this, "Edit Student", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(fullName, 18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(userLabel, gbc);

        JTextField userField = new JTextField(username, 18);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(passLabel, gbc);

        JTextField passField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String usern = userField.getText().trim();
            String pass = passField.getText().trim();
            if (name.isEmpty() || usern.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name and username required!");
                return;
            }
            // if password empty -> keep old (we'll pass same or empty; AdminDAO.updateStudent updates user record fully, so pass current pass to avoid blank)
            String passToUse = pass.isEmpty() ? "": pass;
            if (AdminDAO.updateStudent(studentId, usern, passToUse.isEmpty() ? "" : passToUse, name)) {
                JOptionPane.showMessageDialog(dialog, "Student updated!");
                dialog.dispose();
                loadStudents();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error updating student!");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedStudent() {
        int sel = studentsTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int studentId = Integer.parseInt(String.valueOf(studentsModel.getValueAt(sel, 0)));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected student? This will remove user and student records.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (AdminDAO.deleteStudent(studentId)) {
            JOptionPane.showMessageDialog(this, "Deleted.");
            loadStudents(); loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting student.");
        }
    }

    // ===== Teacher dialogs & actions =====
    private void showAddTeacherDialog() {
        JDialog dialog = new JDialog(this, "Add Teacher", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(userLabel, gbc);

        JTextField userField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(passLabel, gbc);

        JTextField passField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }
            if (AdminDAO.addTeacher(username, password, name)) {
                JOptionPane.showMessageDialog(dialog, "Teacher added successfully!");
                dialog.dispose();
                loadTeachers();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error adding teacher!");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditTeacherDialog() {
        int sel = teachersTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a teacher first."); return; }
        int teacherId = Integer.parseInt(String.valueOf(teachersModel.getValueAt(sel, 0)));
        String username = String.valueOf(teachersModel.getValueAt(sel, 2));
        String fullName = String.valueOf(teachersModel.getValueAt(sel, 3));

        JDialog dialog = new JDialog(this, "Edit Teacher", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(fullName, 18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(userLabel, gbc);

        JTextField userField = new JTextField(username, 18);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(passLabel, gbc);

        JTextField passField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String usern = userField.getText().trim();
            String pass = passField.getText().trim();
            if (name.isEmpty() || usern.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name and username required!");
                return;
            }
            String passToUse = pass.isEmpty() ? "" : pass;
            if (AdminDAO.updateTeacher(teacherId, usern, passToUse.isEmpty() ? "" : passToUse, name)) {
                JOptionPane.showMessageDialog(dialog, "Teacher updated!");
                dialog.dispose();
                loadTeachers();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error updating teacher!");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedTeacher() {
        int sel = teachersTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a teacher first."); return; }
        int teacherId = Integer.parseInt(String.valueOf(teachersModel.getValueAt(sel, 0)));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected teacher? This will remove user and teacher records.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (AdminDAO.deleteTeacher(teacherId)) {
            JOptionPane.showMessageDialog(this, "Deleted.");
            loadTeachers(); loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting teacher.");
        }
    }

    // ===== Subject dialogs & actions =====
    private void showAddSubjectDialog() {
        JDialog dialog = new JDialog(this, "Add Subject", true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Subject Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel teacherLabel = new JLabel("Teacher ID (optional):");
        teacherLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(teacherLabel, gbc);

        JTextField teacherField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(teacherField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String tid = teacherField.getText().trim();
            Integer teacherId = null;
            if (!tid.isEmpty()) {
                try { teacherId = Integer.parseInt(tid); } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Teacher ID must be number"); return; }
            }
            if (name.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Subject name required"); return; }
            if (AdminDAO.addSubject(name, teacherId)) {
                JOptionPane.showMessageDialog(dialog, "Subject added!");
                dialog.dispose();
                loadSubjects();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error adding subject");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditSubjectDialog() {
        int sel = subjectsTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a subject first."); return; }
        int subjectId = Integer.parseInt(String.valueOf(subjectsModel.getValueAt(sel, 0)));
        String subjectName = String.valueOf(subjectsModel.getValueAt(sel, 1));
        String teacherIdStr = String.valueOf(subjectsModel.getValueAt(sel, 2));

        JDialog dialog = new JDialog(this, "Edit Subject", true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Subject Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(subjectName, 18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        JLabel teacherLabel = new JLabel("Teacher ID (optional):");
        teacherLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(teacherLabel, gbc);

        JTextField teacherField = new JTextField(teacherIdStr.equals("0") ? "" : teacherIdStr, 18);
        gbc.gridx = 1;
        panel.add(teacherField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String tid = teacherField.getText().trim();
            Integer teacherId = null;
            if (!tid.isEmpty()) {
                try { teacherId = Integer.parseInt(tid); } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Teacher ID must be number"); return; }
            }
            if (name.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Subject name required"); return; }
            if (AdminDAO.updateSubject(subjectId, name, teacherId)) {
                JOptionPane.showMessageDialog(dialog, "Subject updated!");
                dialog.dispose();
                loadSubjects();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error updating subject");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedSubject() {
        int sel = subjectsTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a subject first."); return; }
        int subjectId = Integer.parseInt(String.valueOf(subjectsModel.getValueAt(sel, 0)));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected subject?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (AdminDAO.deleteSubject(subjectId)) {
            JOptionPane.showMessageDialog(this, "Subject deleted.");
            loadSubjects();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting subject.");
        }
    }


    private void deleteSelectedAssignment() {
        int sel = assignmentsTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select an assignment first."); return; }
        int assignmentId = Integer.parseInt(String.valueOf(assignmentsModel.getValueAt(sel, 0)));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected assignment?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (AdminDAO.deleteAssignment(assignmentId)) {
            JOptionPane.showMessageDialog(this, "Assignment deleted.");
            loadAssignments();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting assignment.");
        }
    }

    // ===== Users actions =====
    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add User", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(nameLabel, gbc);
        JTextField nameField = new JTextField(18); gbc.gridx = 1; panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(userLabel, gbc);
        JTextField userField = new JTextField(18); gbc.gridx = 1; panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(passLabel, gbc);
        JTextField passField = new JTextField(18); gbc.gridx = 1; panel.add(passField, gbc);

        JLabel roleLabel = new JLabel("Role (student/teacher/admin):");
        roleLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(roleLabel, gbc);
        JTextField roleField = new JTextField(18); gbc.gridx = 1; panel.add(roleField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String fullname = nameField.getText().trim();
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            String role = roleField.getText().trim().toLowerCase();
            if (fullname.isEmpty() || username.isEmpty() || password.isEmpty() || role.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields required.");
                return;
            }
            if (!(role.equals("student") || role.equals("teacher") || role.equals("admin"))) {
                JOptionPane.showMessageDialog(dialog, "Role must be student, teacher or admin.");
                return;
            }
            if (AdminDAO.addUser(username, password, role, fullname)) {
                JOptionPane.showMessageDialog(dialog, "User added.");
                dialog.dispose();
                loadUsers(); loadStudents(); loadTeachers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error adding user.");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditUserDialog() {
        int sel = usersTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int userId = Integer.parseInt(String.valueOf(usersModel.getValueAt(sel, 0)));
        String username = String.valueOf(usersModel.getValueAt(sel, 1));
        String role = String.valueOf(usersModel.getValueAt(sel, 2));
        String fullName = String.valueOf(usersModel.getValueAt(sel, 3));

        JDialog dialog = new JDialog(this, "Edit User", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.CARD_BG);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 0; panel.add(nameLabel, gbc);
        JTextField nameField = new JTextField(fullName,18); gbc.gridx = 1; panel.add(nameField, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(userLabel, gbc);
        JTextField userField = new JTextField(username,18); gbc.gridx = 1; panel.add(userField, gbc);

        JLabel passLabel = new JLabel("Password (leave blank to keep):");
        passLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(passLabel, gbc);
        JTextField passField = new JTextField(18); gbc.gridx = 1; panel.add(passField, gbc);

        JLabel roleLabel = new JLabel("Role (student/teacher/admin):");
        roleLabel.setForeground(ThemeColors.LIGHT_TEXT);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(roleLabel, gbc);
        JTextField roleField = new JTextField(role,18); gbc.gridx = 1; panel.add(roleField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setBackground(ThemeColors.CARD_BG);
        RoundedButton save = new RoundedButton(" Save", ThemeColors.SUCCESS, ThemeColors.SUCCESS.brighter(), 15);
        RoundedButton cancel = new RoundedButton(" Cancel", ThemeColors.DANGER, ThemeColors.DANGER.brighter(), 15);
        save.addActionListener(e -> {
            String fullname = nameField.getText().trim();
            String usern = userField.getText().trim();
            String pass = passField.getText().trim();
            String roleNew = roleField.getText().trim().toLowerCase();
            if (fullname.isEmpty() || usern.isEmpty() || roleNew.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name, username and role required.");
                return;
            }
            if (!(roleNew.equals("student") || roleNew.equals("teacher") || roleNew.equals("admin"))) {
                JOptionPane.showMessageDialog(dialog, "Role must be student, teacher or admin.");
                return;
            }
            String passToUse = pass.isEmpty() ? "" : pass;
            if (AdminDAO.updateUser(userId, usern, passToUse, roleNew, fullname)) {
                JOptionPane.showMessageDialog(dialog, "User updated.");
                dialog.dispose();
                loadUsers(); loadStudents(); loadTeachers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error updating user.");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(save); buttons.add(cancel);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(buttons, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedUser() {
        int sel = usersTable.getSelectedRow();
        if (sel == -1) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int userId = Integer.parseInt(String.valueOf(usersModel.getValueAt(sel, 0)));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected user? This will remove associated records.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (AdminDAO.deleteUser(userId)) {
            JOptionPane.showMessageDialog(this, "User deleted.");
            loadUsers(); loadStudents(); loadTeachers();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting user.");
        }
    }
}

/* ============================
   ========== Main ============
   ============================ */
public class Main {
    public static void main(String[] args) {
        // Test database connection
        Connection testConn = DBConnection.getConnection();
        if (testConn == null) {
            JOptionPane.showMessageDialog(null,
                    "❌ Cannot connect to database!\n" +
                            "Please check:\n" +
                            "1. MySQL is running\n" +
                            "2. Database 'Brother School' exists\n" +
                            "3. Username and password are correct",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else {
            try {
                testConn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}