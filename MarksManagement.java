import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class MarksManagement extends JFrame {

    private JTextField studentIdField, subjectIdField, marksField;

    public MarksManagement() {
        setTitle("Marks Management");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        studentIdField = new JTextField();
        subjectIdField = new JTextField();
        marksField = new JTextField();

        panel.add(new JLabel("Student ID:"));
        panel.add(studentIdField);

        panel.add(new JLabel("Subject ID:"));
        panel.add(subjectIdField);

        panel.add(new JLabel("Marks (0-100):"));
        panel.add(marksField);

        JButton addButton = new JButton("Add Marks");
        JButton viewButton = new JButton("View Marks");
        JButton updateButton = new JButton("Update Marks");
        JButton deleteButton = new JButton("Delete Marks");

        panel.add(addButton);
        panel.add(viewButton);
        panel.add(updateButton);
        panel.add(deleteButton);

        add(panel);

        addButton.addActionListener(e -> addMarks());
        viewButton.addActionListener(e -> viewMarks());
        updateButton.addActionListener(e -> updateMarks());
        deleteButton.addActionListener(e -> deleteMarks());
    }

    private void addMarks() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            int subjectId = Integer.parseInt(subjectIdField.getText().trim());
            double marks = Double.parseDouble(marksField.getText().trim());

            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this,
                        "Marks must be between 0 and 100.");
                return;
            }

            String sql = "INSERT INTO marks " +
                    "(student_id, subject_id, marks_obtained) VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, subjectId);
                ps.setDouble(3, marks);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Marks added successfully!");

                marksField.setText("");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void viewMarks() {
        String sql =
                "SELECT m.student_id, s.name, sub.subject_name, " +
                "m.marks_obtained FROM marks m " +
                "JOIN students s ON m.student_id = s.student_id " +
                "JOIN subjects sub ON m.subject_id = sub.subject_id";

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                double marks = rs.getDouble("marks_obtained");

                data.append("Student ID: ")
                    .append(rs.getInt("student_id"))
                    .append("\nName: ").append(rs.getString("name"))
                    .append("\nSubject: ").append(rs.getString("subject_name"))
                    .append("\nMarks: ").append(marks)
                    .append("\nGrade: ").append(getGrade(marks))
                    .append("\n------------------------\n");
            }

            JTextArea area = new JTextArea(
                    data.length() == 0 ? "No marks found." : data.toString());

            area.setEditable(false);

            JOptionPane.showMessageDialog(this,
                    new JScrollPane(area), "Marks and Grades",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateMarks() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            int subjectId = Integer.parseInt(subjectIdField.getText().trim());
            double marks = Double.parseDouble(marksField.getText().trim());

            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this,
                        "Marks must be between 0 and 100.");
                return;
            }

            String sql = "UPDATE marks SET marks_obtained=? " +
                    "WHERE student_id=? AND subject_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDouble(1, marks);
                ps.setInt(2, studentId);
                ps.setInt(3, subjectId);

                int result = ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        result > 0 ? "Marks updated successfully."
                                   : "Record not found.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteMarks() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            int subjectId = Integer.parseInt(subjectIdField.getText().trim());

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete these marks?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String sql = "DELETE FROM marks " +
                    "WHERE student_id=? AND subject_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, subjectId);

                int result = ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        result > 0 ? "Marks deleted successfully."
                                   : "Record not found.");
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