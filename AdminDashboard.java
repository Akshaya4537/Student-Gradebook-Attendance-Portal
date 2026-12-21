import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Student Gradebook - Admin Dashboard");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 1, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 60, 25, 60));

        JLabel title = new JLabel("ADMIN DASHBOARD", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(title);

        JButton studentButton = new JButton("Manage Students");
        JButton subjectButton = new JButton("Manage Subjects");
        JButton marksButton = new JButton("Manage Marks & Grades");
        JButton attendanceButton = new JButton("Manage Attendance");
        JButton reportsButton = new JButton("Student Performance Reports");
        JButton logoutButton = new JButton("Logout");

        panel.add(studentButton);
        panel.add(subjectButton);
        panel.add(marksButton);
        panel.add(attendanceButton);
        panel.add(reportsButton);
        panel.add(logoutButton);

        studentButton.addActionListener(e ->
            new StudentManagement().setVisible(true));

        subjectButton.addActionListener(e ->
            new SubjectManagement().setVisible(true));

        marksButton.addActionListener(e ->
            new MarksManagement().setVisible(true));

        attendanceButton.addActionListener(e ->
            new AttendanceManagement().setVisible(true));

        reportsButton.addActionListener(e ->
            new PerformanceReport().setVisible(true));

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        add(panel);
    }
}