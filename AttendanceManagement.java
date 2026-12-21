import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AttendanceManagement extends JFrame {

    private JTextField studentIdField, dateField;
    private JComboBox<String> statusBox;

    public AttendanceManagement() {
        setTitle("Attendance Management");
        setSize(500, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        studentIdField = new JTextField();
        dateField = new JTextField();
        statusBox = new JComboBox<>(new String[]{"Present", "Absent"});

        panel.add(new JLabel("Student ID:"));
        panel.add(studentIdField);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        panel.add(new JLabel("Attendance Status:"));
        panel.add(statusBox);

        JButton markButton = new JButton("Mark Attendance");
        JButton viewButton = new JButton("View Attendance");
        JButton updateButton = new JButton("Update Attendance");
        JButton deleteButton = new JButton("Delete Attendance");

        panel.add(markButton);
        panel.add(viewButton);
        panel.add(updateButton);
        panel.add(deleteButton);

        add(panel);

        markButton.addActionListener(e -> markAttendance());
        viewButton.addActionListener(e -> viewAttendance());
        updateButton.addActionListener(e -> updateAttendance());
        deleteButton.addActionListener(e -> deleteAttendance());
    }

    private void markAttendance() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            Date date = Date.valueOf(dateField.getText().trim());
            String status = statusBox.getSelectedItem().toString();

            String sql = "INSERT INTO attendance " +
                    "(student_id, attendance_date, status) VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setDate(2, date);
                ps.setString(3, status);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Attendance marked successfully!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void viewAttendance() {
        String sql = "SELECT a.student_id, s.name, a.attendance_date, a.status " +
                "FROM attendance a JOIN students s " +
                "ON a.student_id = s.student_id " +
                "ORDER BY a.attendance_date DESC";

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.append("Student ID: ")
                    .append(rs.getInt("student_id"))
                    .append("\nName: ").append(rs.getString("name"))
                    .append("\nDate: ").append(rs.getDate("attendance_date"))
                    .append("\nStatus: ").append(rs.getString("status"))
                    .append("\n------------------------\n");
            }

            JTextArea area = new JTextArea(
                    data.length() == 0 ? "No attendance records found."
                                       : data.toString());

            area.setEditable(false);

            JOptionPane.showMessageDialog(this,
                    new JScrollPane(area), "Attendance Records",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateAttendance() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            Date date = Date.valueOf(dateField.getText().trim());
            String status = statusBox.getSelectedItem().toString();

            String sql = "UPDATE attendance SET status=? " +
                    "WHERE student_id=? AND attendance_date=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, studentId);
                ps.setDate(3, date);

                int result = ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        result > 0 ? "Attendance updated successfully."
                                   : "Attendance record not found.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteAttendance() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            Date date = Date.valueOf(dateField.getText().trim());

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this attendance record?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String sql = "DELETE FROM attendance " +
                    "WHERE student_id=? AND attendance_date=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setDate(2, date);

                int result = ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        result > 0 ? "Attendance deleted successfully."
                                   : "Record not found.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}