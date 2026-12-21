import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PerformanceReport extends JFrame {

    public PerformanceReport() {
        setTitle("Student Performance Report");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Arial", Font.PLAIN, 14));

        add(new JScrollPane(reportArea));

        loadReports(reportArea);
    }

    private void loadReports(JTextArea area) {

        String sql =
            "SELECT s.student_id, s.name, " +
            "COALESCE(AVG(m.marks_obtained), 0) AS average_marks " +
            "FROM students s " +
            "LEFT JOIN marks m ON s.student_id = m.student_id " +
            "GROUP BY s.student_id, s.name";

        StringBuilder report = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                double average = rs.getDouble("average_marks");

                String grade = average >= 90 ? "A+" :
                               average >= 80 ? "A" :
                               average >= 70 ? "B" :
                               average >= 60 ? "C" :
                               average >= 50 ? "D" : "F";

                report.append("Student ID: ")
                    .append(rs.getInt("student_id"))
                    .append("\nName: ")
                    .append(rs.getString("name"))
                    .append("\nAverage Marks: ")
                    .append(String.format("%.2f", average))
                    .append("\nGrade: ")
                    .append(grade)
                    .append("\n\n-----------------------------\n\n");
            }

            area.setText(report.length() == 0
                ? "No student records found."
                : report.toString());

        } catch (Exception ex) {
            area.setText("Error: " + ex.getMessage());
        }
    }
}