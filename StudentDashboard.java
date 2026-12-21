import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {

    private int studentId;

    public StudentDashboard(int studentId) {
        this.studentId = studentId;

        setTitle("Student Gradebook - Student Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel title = new JLabel("STUDENT DASHBOARD", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JButton profileButton = new JButton("View Profile");
        JButton marksButton = new JButton("View Subjects & Marks");
        JButton attendanceButton = new JButton("View Attendance");
        JButton logoutButton = new JButton("Logout");

        panel.add(title);
        panel.add(profileButton);
        panel.add(marksButton);
        panel.add(attendanceButton);
        panel.add(logoutButton);

        add(panel);

        profileButton.addActionListener(e -> viewProfile());
        marksButton.addActionListener(e -> viewMarks());
        attendanceButton.addActionListener(e -> viewAttendance());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void viewProfile() {
        String sql = "SELECT * FROM students WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String data =
                            "Student ID: " + rs.getInt("student_id") +
                            "\nName: " + rs.getString("name") +
                            "\nEmail: " + rs.getString("email") +
                            "\nDepartment: " + rs.getString("department") +
                            "\nYear: " + rs.getInt("year_of_study");

                    JOptionPane.showMessageDialog(this, data,
                            "My Profile", JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void viewMarks() {
        String sql =
                "SELECT sub.subject_name, m.marks_obtained " +
                "FROM marks m JOIN subjects sub " +
                "ON m.subject_id = sub.subject_id " +
                "WHERE m.student_id=?";

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double marks = rs.getDouble("marks_obtained");

                    data.append("Subject: ")
                        .append(rs.getString("subject_name"))
                        .append("\nMarks: ").append(marks)
                        .append("\nGrade: ").append(getGrade(marks))
                        .append("\n------------------------\n");
                }
            }

            JOptionPane.showMessageDialog(this,
                    data.length() == 0 ? "No marks available."
                                       : data.toString(),
                    "My Marks & Grades",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void viewAttendance() {
        String sql =
                "SELECT COUNT(*) AS total, " +
                "SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) AS present " +
                "FROM attendance WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");

                    double percentage = total == 0
                            ? 0 : (present * 100.0) / total;

                    String data =
                            "Total Classes: " + total +
                            "\nPresent: " + present +
                            "\nAbsent: " + (total - present) +
                            "\nAttendance Percentage: " +
                            String.format("%.2f%%", percentage);

                    JOptionPane.showMessageDialog(this, data,
                            "My Attendance", JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private String getGrade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}