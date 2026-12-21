import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentManagement extends JFrame {

    JTextField idField, nameField, emailField;
    JTextField departmentField, yearField;
    JTextField usernameField, passwordField;

    public StudentManagement() {
        setTitle("Student Management");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        idField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        departmentField = new JTextField();
        yearField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JTextField();

        panel.add(new JLabel("Student ID (Update/Delete):"));
        panel.add(idField);

        panel.add(new JLabel("Student Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Department:"));
        panel.add(departmentField);

        panel.add(new JLabel("Year of Study:"));
        panel.add(yearField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton addButton = new JButton("Add Student");
        JButton viewButton = new JButton("View Students");
        JButton updateButton = new JButton("Update Student");
        JButton deleteButton = new JButton("Delete Student");

        panel.add(addButton);
        panel.add(viewButton);
        panel.add(updateButton);
        panel.add(deleteButton);

        add(panel);

        addButton.addActionListener(e -> addStudent());
        viewButton.addActionListener(e -> viewStudents());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
    }

    private void addStudent() {
        String sql = "INSERT INTO students " +
            "(name,email,department,year_of_study) VALUES (?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, emailField.getText().trim().isEmpty()
                ? null : emailField.getText().trim());
            ps.setString(3, departmentField.getText().trim());
            ps.setInt(4, Integer.parseInt(yearField.getText().trim()));

            ps.executeUpdate();

            int studentId;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                studentId = rs.getInt(1);
            }

            String userSql = "INSERT INTO users " +
                "(username,password,role,student_id) VALUES (?,?,'STUDENT',?)";

            try (PreparedStatement userPs = con.prepareStatement(userSql)) {
                userPs.setString(1, usernameField.getText().trim());
                userPs.setString(2, passwordField.getText());
                userPs.setInt(3, studentId);
                userPs.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                "Student added successfully! ID: " + studentId);

            clearFields();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void viewStudents() {
        String sql = "SELECT * FROM students";
        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.append("ID: ").append(rs.getInt("student_id"))
                    .append("\nName: ").append(rs.getString("name"))
                    .append("\nEmail: ").append(rs.getString("email"))
                    .append("\nDepartment: ").append(rs.getString("department"))
                    .append("\nYear: ").append(rs.getInt("year_of_study"))
                    .append("\n------------------------\n");
            }

            JTextArea area = new JTextArea(
                data.length() == 0 ? "No students found." : data.toString());

            area.setEditable(false);

            JOptionPane.showMessageDialog(this,
                new JScrollPane(area), "Student List",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        String sql = "UPDATE students SET name=?, email=?, " +
            "department=?, year_of_study=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, emailField.getText().trim().isEmpty()
                ? null : emailField.getText().trim());
            ps.setString(3, departmentField.getText().trim());
            ps.setInt(4, Integer.parseInt(yearField.getText().trim()));
            ps.setInt(5, Integer.parseInt(idField.getText().trim()));

            int result = ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                result > 0 ? "Student updated successfully."
                           : "Student ID not found.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this student and related records?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        String id = idField.getText().trim();

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int studentId = Integer.parseInt(id);

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM marks WHERE student_id=?")) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM attendance WHERE student_id=?")) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM users WHERE student_id=?")) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM students WHERE student_id=?")) {
                    ps.setInt(1, studentId);

                    int result = ps.executeUpdate();
                    con.commit();

                    JOptionPane.showMessageDialog(this,
                        result > 0 ? "Student deleted successfully."
                                   : "Student ID not found.");
                }

            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        departmentField.setText("");
        yearField.setText("");
        usernameField.setText("");
        passwordField.setText("");
    }
}